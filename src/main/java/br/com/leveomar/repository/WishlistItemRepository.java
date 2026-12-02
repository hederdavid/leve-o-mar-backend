package br.com.leveomar.repository;

import br.com.leveomar.domain.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, String> {
    @Query("SELECT w FROM WishlistItem w JOIN FETCH w.product WHERE w.userId = :userId ORDER BY w.addedAt DESC")
    List<WishlistItem> findByUserIdWithProduct(@Param("userId") String userId);

    Optional<WishlistItem> findByUserIdAndProductId(String userId, String productId);
    void deleteByUserIdAndProductId(String userId, String productId);
}
