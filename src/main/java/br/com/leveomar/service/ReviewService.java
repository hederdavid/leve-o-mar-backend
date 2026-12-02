package br.com.leveomar.service;

import br.com.leveomar.domain.Product;
import br.com.leveomar.domain.Review;
import br.com.leveomar.dto.ReviewDtos.*;
import br.com.leveomar.exception.NotFoundException;
import br.com.leveomar.repository.OrderRepository;
import br.com.leveomar.repository.ProductRepository;
import br.com.leveomar.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final DtoMapper mapper;

    public ReviewService(
            ReviewRepository reviewRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            DtoMapper mapper
    ) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getByProductId(String productId, Integer starFilter) {
        List<Review> list = (starFilter != null && starFilter >= 1 && starFilter <= 5)
                ? reviewRepository.findByProductIdAndRatingOrderByCreatedTimestampDesc(productId, starFilter)
                : reviewRepository.findByProductIdOrderByCreatedTimestampDesc(productId);
        return list.stream().map(mapper::toReviewResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReviewStatsResponse getStatsByProductId(String productId) {
        List<Review> list = reviewRepository.findByProductIdOrderByCreatedTimestampDesc(productId);
        if (list.isEmpty()) {
            Map<Integer, Integer> emptyDist = new LinkedHashMap<>();
            emptyDist.put(5, 100);
            emptyDist.put(4, 0);
            emptyDist.put(3, 0);
            emptyDist.put(2, 0);
            emptyDist.put(1, 0);
            return new ReviewStatsResponse(5.0, 0, emptyDist);
        }

        int total = list.size();
        double avg = list.stream().mapToInt(Review::getRating).average().orElse(5.0);
        double roundedAvg = BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP).doubleValue();

        Map<Integer, Integer> dist = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            final int s = star;
            long count = list.stream().filter(r -> r.getRating() == s).count();
            dist.put(star, (int) Math.round((count * 100.0) / total));
        }

        return new ReviewStatsResponse(roundedAvg, total, dist);
    }

    @Transactional
    public ReviewResponse addReview(String productId, CreateReviewRequest req, String authenticatedUserId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado: " + productId));

        boolean verified = authenticatedUserId != null
                && orderRepository.hasUserPurchasedProduct(authenticatedUserId, productId);

        DateTimeFormatter brFmt = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));

        Review r = new Review();
        r.setProductId(productId);
        r.setUserId(authenticatedUserId);
        r.setAuthor(req.author().trim());
        r.setCity(req.city().trim());
        r.setUf(req.uf().trim().toUpperCase());
        r.setRating(req.rating());
        r.setTitle((req.title() != null && !req.title().isBlank()) ? req.title().trim() : "Avaliação de Colecionador");
        r.setComment(req.comment().trim());
        r.setVerifiedPurchase(verified);
        r.setLikesCount(0);
        r.setCreatedAt(LocalDate.now().format(brFmt));

        Review saved = reviewRepository.save(r);
        recalculateProductRating(product);
        return mapper.toReviewResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllAdmin() {
        return reviewRepository.findAllByOrderByCreatedTimestampDesc().stream()
                .map(mapper::toReviewResponse)
                .toList();
    }

    @Transactional
    public void deleteReview(String reviewId) {
        Review r = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("Avaliação não encontrada."));
        String productId = r.getProductId();
        reviewRepository.delete(r);
        productRepository.findById(productId).ifPresent(this::recalculateProductRating);
    }

    private void recalculateProductRating(Product product) {
        List<Review> list = reviewRepository.findByProductIdOrderByCreatedTimestampDesc(product.getId());
        product.setReviewCount(list.size());
        if (list.isEmpty()) {
            product.setRating(BigDecimal.valueOf(5.00));
        } else {
            double avg = list.stream().mapToInt(Review::getRating).average().orElse(5.0);
            product.setRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        }
        productRepository.save(product);
    }
}
