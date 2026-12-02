package br.com.leveomar.service;

import br.com.leveomar.domain.Order;
import br.com.leveomar.domain.OrderStatus;
import br.com.leveomar.domain.Product;
import br.com.leveomar.domain.User;
import br.com.leveomar.domain.UserRole;
import br.com.leveomar.dto.AdminDtos.AdminUserSummaryResponse;
import br.com.leveomar.dto.AdminDtos.DashboardSummaryResponse;
import br.com.leveomar.dto.AdminDtos.UploadResponse;
import br.com.leveomar.exception.BusinessException;
import br.com.leveomar.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class AdminService {

    private static final Map<String, String> ALLOWED_MIME_EXT = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final NewsletterSubscriberRepository newsletterRepository;
    private final DtoMapper mapper;
    private final Path uploadDir;

    public AdminService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            NewsletterSubscriberRepository newsletterRepository,
            DtoMapper mapper,
            @Value("${app.upload.dir:uploads}") String uploadDir
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.newsletterRepository = newsletterRepository;
        this.mapper = mapper;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        List<Order> orders = orderRepository.findAll();
        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (OrderStatus s : OrderStatus.values()) {
            byStatus.put(s.name(), 0L);
        }
        orders.forEach(o -> byStatus.merge(o.getStatus().name(), 1L, Long::sum));

        long customersCount = userRepository.findAll().stream()
                .filter(u -> u.getRole() == UserRole.CUSTOMER)
                .count();

        List<Product> lowStock = productRepository.findByActiveTrueAndStockLessThanEqualOrderByStockAsc(15);

        return new DashboardSummaryResponse(
                totalRevenue,
                orders.size(),
                customersCount,
                productRepository.count(),
                newsletterRepository.count(),
                byStatus,
                lowStock.stream().map(mapper::toProductResponse).toList()
        );
    }

    @Transactional(readOnly = true)
    public List<AdminUserSummaryResponse> listUsers() {
        List<Order> orders = orderRepository.findAll();
        Map<String, Long> countByUser = new HashMap<>();
        orders.stream()
                .filter(o -> o.getUserId() != null)
                .forEach(o -> countByUser.merge(o.getUserId(), 1L, Long::sum));

        return userRepository.findAll().stream()
                .sorted(Comparator.comparing(User::getCreatedAt).reversed())
                .map(u -> new AdminUserSummaryResponse(
                        u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                        u.getRole().name(), u.getCreatedAt(), countByUser.getOrDefault(u.getId(), 0L)
                ))
                .toList();
    }

    public UploadResponse storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Selecione um arquivo de imagem para enviar.");
        }
        String contentType = file.getContentType();
        String ext = contentType == null ? null : ALLOWED_MIME_EXT.get(contentType.toLowerCase(Locale.ROOT));
        if (ext == null) {
            throw new BusinessException("Formato de imagem inválido. Utilize JPG, PNG ou WEBP.");
        }

        try {
            Files.createDirectories(uploadDir);
            String filename = "lom-" + UUID.randomUUID() + ext;
            Path target = uploadDir.resolve(filename).normalize();
            if (!target.startsWith(uploadDir)) {
                throw new BusinessException("Nome de arquivo inválido.");
            }
            file.transferTo(target);
            return new UploadResponse("/uploads/" + filename, filename);
        } catch (IOException ex) {
            throw new BusinessException("Falha ao salvar imagem enviada.");
        }
    }
}
