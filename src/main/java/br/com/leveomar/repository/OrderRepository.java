package br.com.leveomar.repository;

import br.com.leveomar.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("SELECT o FROM Order o WHERE UPPER(o.trackingCode) = UPPER(:code) OR UPPER(o.orderNumber) = UPPER(:code)")
    Optional<Order> findByTrackingCodeOrOrderNumber(@Param("code") String code);

    @Query("""
            SELECT COUNT(oi) > 0 FROM OrderItem oi
            JOIN oi.order o
            WHERE o.userId = :userId AND oi.product.id = :productId
            """)
    boolean hasUserPurchasedProduct(@Param("userId") String userId, @Param("productId") String productId);
}
