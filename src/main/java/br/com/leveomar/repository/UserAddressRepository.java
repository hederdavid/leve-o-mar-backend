package br.com.leveomar.repository;

import br.com.leveomar.domain.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAddressRepository extends JpaRepository<UserAddress, String> {
    List<UserAddress> findByUserIdOrderByIsDefaultDesc(String userId);
    Optional<UserAddress> findByIdAndUserId(String id, String userId);
}
