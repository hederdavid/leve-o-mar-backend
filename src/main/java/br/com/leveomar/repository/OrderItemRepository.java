package br.com.leveomar.repository;

import br.com.leveomar.domain.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, String> {
    List<OrderItem> findByOrderIdOrderByAddedAtAsc(String orderId);
    List<OrderItem> findByOrderIdIn(List<String> orderIds);
}
