package br.com.leveomar.repository;

import br.com.leveomar.domain.OrderPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderPaymentRepository extends JpaRepository<OrderPayment, String> {
    Optional<OrderPayment> findByOrderId(String orderId);
    List<OrderPayment> findByOrderIdIn(List<String> orderIds);
}
