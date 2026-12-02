package br.com.leveomar.repository;

import br.com.leveomar.domain.Beach;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BeachRepository extends JpaRepository<Beach, String> {
    List<Beach> findByActiveTrueOrderByFeaturedDescNameAsc();
    List<Beach> findByActiveTrueAndFeaturedTrueOrderByNameAsc();
    List<Beach> findByActiveTrueAndRegionOrderByNameAsc(String region);
    Optional<Beach> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
