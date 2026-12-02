package br.com.leveomar.repository;

import br.com.leveomar.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, String> {
    List<Review> findByProductIdOrderByCreatedTimestampDesc(String productId);
    List<Review> findByProductIdAndRatingOrderByCreatedTimestampDesc(String productId, int rating);
    List<Review> findAllByOrderByCreatedTimestampDesc();
}
