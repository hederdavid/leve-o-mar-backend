package br.com.leveomar.service;

import br.com.leveomar.domain.*;
import br.com.leveomar.dto.AuthDtos.*;
import br.com.leveomar.dto.BeachDtos.CoordinatesDto;
import br.com.leveomar.exception.NotFoundException;
import br.com.leveomar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserAddressRepository addressRepository;
    private final UserBadgeRepository badgeRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final DtoMapper mapper;

    public UserService(
            UserRepository userRepository,
            UserAddressRepository addressRepository,
            UserBadgeRepository badgeRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository,
            DtoMapper mapper
    ) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.badgeRepository = badgeRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(String userId) {
        User user = findUserOrThrow(userId);
        return buildUserResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(String userId, UpdateProfileRequest req) {
        User user = findUserOrThrow(userId);
        user.setName(req.name().trim());
        user.setPhone(req.phone() != null ? req.phone().trim() : null);
        user.setCpf(req.cpf() != null ? req.cpf().trim() : null);
        if (req.avatarUrl() != null && !req.avatarUrl().isBlank()) {
            user.setAvatarUrl(req.avatarUrl().trim());
        }
        user = userRepository.save(user);
        return buildUserResponse(user);
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> listAddresses(String userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDesc(userId).stream()
                .map(mapper::toAddressResponse)
                .toList();
    }

    @Transactional
    public AddressResponse createAddress(String userId, AddressRequest req) {
        User user = findUserOrThrow(userId);
        List<UserAddress> existing = addressRepository.findByUserIdOrderByIsDefaultDesc(userId);
        boolean makeDefault = req.isDefault() || existing.isEmpty();

        if (makeDefault) {
            existing.forEach(a -> a.setDefault(false));
            addressRepository.saveAll(existing);
        }

        UserAddress address = new UserAddress();
        address.setUser(user);
        address.setLabel((req.label() == null || req.label().isBlank()) ? "Endereço" : req.label().trim());
        address.setDefault(makeDefault);
        address.setCep(req.cep().trim());
        address.setStreet(req.street().trim());
        address.setNumber(req.number().trim());
        address.setComplement(req.complement() != null ? req.complement().trim() : null);
        address.setNeighborhood(req.neighborhood().trim());
        address.setCity(req.city().trim());
        address.setState(req.state().trim().toUpperCase());

        return mapper.toAddressResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse updateAddress(String userId, String addressId, AddressRequest req) {
        UserAddress address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new NotFoundException("Endereço não encontrado."));

        if (req.isDefault() && !address.isDefault()) {
            List<UserAddress> all = addressRepository.findByUserIdOrderByIsDefaultDesc(userId);
            all.forEach(a -> a.setDefault(a.getId().equals(addressId)));
            addressRepository.saveAll(all);
        }

        address.setLabel((req.label() == null || req.label().isBlank()) ? address.getLabel() : req.label().trim());
        address.setCep(req.cep().trim());
        address.setStreet(req.street().trim());
        address.setNumber(req.number().trim());
        address.setComplement(req.complement() != null ? req.complement().trim() : null);
        address.setNeighborhood(req.neighborhood().trim());
        address.setCity(req.city().trim());
        address.setState(req.state().trim().toUpperCase());

        return mapper.toAddressResponse(addressRepository.save(address));
    }

    @Transactional
    public List<AddressResponse> setDefaultAddress(String userId, String addressId) {
        addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new NotFoundException("Endereço não encontrado."));

        List<UserAddress> all = addressRepository.findByUserIdOrderByIsDefaultDesc(userId);
        all.forEach(a -> a.setDefault(a.getId().equals(addressId)));
        addressRepository.saveAll(all);

        return all.stream()
                .sorted((a, b) -> Boolean.compare(b.isDefault(), a.isDefault()))
                .map(mapper::toAddressResponse)
                .toList();
    }

    @Transactional
    public void deleteAddress(String userId, String addressId) {
        UserAddress address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new NotFoundException("Endereço não encontrado."));
        boolean wasDefault = address.isDefault();
        addressRepository.delete(address);

        if (wasDefault) {
            List<UserAddress> remaining = addressRepository.findByUserIdOrderByIsDefaultDesc(userId);
            if (!remaining.isEmpty()) {
                remaining.get(0).setDefault(true);
                addressRepository.save(remaining.get(0));
            }
        }
    }

    @Transactional(readOnly = true)
    public PassportResponse getPassport(String userId) {
        findUserOrThrow(userId);
        List<Product> bottles = productRepository.findByActiveTrueAndProductTypeOrderByCreatedAtAsc(ProductType.BOTTLE);
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<String> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> items = orderIds.isEmpty() ? List.of() : orderItemRepository.findByOrderIdIn(orderIds);

        Map<String, Order> orderById = new HashMap<>();
        orders.forEach(o -> orderById.put(o.getId(), o));

        Map<String, PassportStampResponse> stampByProductSlug = new LinkedHashMap<>();
        Set<String> regions = new LinkedHashSet<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.of("America/Sao_Paulo"));

        for (OrderItem item : items) {
            Product p = item.getProduct();
            if (p.getProductType() != ProductType.BOTTLE) continue;
            regions.add(p.getRegion());
            if (!stampByProductSlug.containsKey(p.getSlug())) {
                Order o = orderById.get(item.getOrder().getId());
                stampByProductSlug.put(p.getSlug(), new PassportStampResponse(
                        "stamp-" + p.getId(),
                        p.getBeachId(),
                        p.getBeachName(),
                        p.getState(),
                        p.getRegion(),
                        new CoordinatesDto(p.getLat(), p.getLng()),
                        p.getWaterType(),
                        o != null ? fmt.format(o.getCreatedAt()) : "",
                        o != null ? o.getOrderNumber() : "",
                        p.getEditionNumber()
                ));
            }
        }

        int total = Math.max(bottles.size(), 1);
        int collected = stampByProductSlug.size();
        int pct = (int) Math.round((collected * 100.0) / total);

        return new PassportResponse(bottles.size(), collected, pct, List.copyOf(regions), List.copyOf(stampByProductSlug.values()));
    }

    public UserResponse buildUserResponse(User user) {
        List<UserAddress> addresses = addressRepository.findByUserIdOrderByIsDefaultDesc(user.getId());
        List<UserBadge> badges = badgeRepository.findByUserId(user.getId());
        int distinctBeaches = countDistinctBottlesCollected(user.getId());

        String tier;
        if (distinctBeaches >= 5) {
            tier = "Guardião dos Mares";
        } else if (distinctBeaches >= 2) {
            tier = "Navegador da Costa";
        } else {
            tier = "Explorador da Areia";
        }

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getCpf(),
                user.getAvatarUrl(),
                user.getRole(),
                user.getCreatedAt(),
                tier,
                distinctBeaches,
                badges.stream().map(mapper::toBadgeResponse).toList(),
                addresses.stream().map(mapper::toAddressResponse).toList()
        );
    }

    private int countDistinctBottlesCollected(String userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (orders.isEmpty()) return 0;
        List<String> orderIds = orders.stream().map(Order::getId).toList();
        return (int) orderItemRepository.findByOrderIdIn(orderIds).stream()
                .map(OrderItem::getProduct)
                .filter(p -> p.getProductType() == ProductType.BOTTLE)
                .map(Product::getId)
                .distinct()
                .count();
    }

    private User findUserOrThrow(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
    }
}
