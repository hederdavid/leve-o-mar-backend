package br.com.leveomar.repository;

import br.com.leveomar.domain.Product;
import br.com.leveomar.domain.ProductType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlug(String slug);
    boolean existsBySlug(String slug);
    Optional<Product> findFirstByBeachIdAndActiveTrueAndProductType(String beachId, ProductType productType);
    List<Product> findByActiveTrueAndProductTypeOrderByCreatedAtAsc(ProductType productType);
    List<Product> findByActiveTrueAndProductTypeAndIdNot(ProductType productType, String id);
    List<Product> findByActiveTrueAndStockLessThanEqualOrderByStockAsc(int threshold);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id IN :ids")
    List<Product> findAllByIdInForUpdate(@Param("ids") List<String> ids);
}
