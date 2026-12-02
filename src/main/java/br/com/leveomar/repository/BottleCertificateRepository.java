package br.com.leveomar.repository;

import br.com.leveomar.domain.BottleCertificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BottleCertificateRepository extends JpaRepository<BottleCertificate, String> {
    List<BottleCertificate> findByOrderId(String orderId);
    List<BottleCertificate> findByOrderIdIn(List<String> orderIds);
}
