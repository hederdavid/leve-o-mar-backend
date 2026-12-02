package br.com.leveomar.repository;

import br.com.leveomar.domain.OrderTrackingEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderTrackingEventRepository extends JpaRepository<OrderTrackingEvent, String> {
    List<OrderTrackingEvent> findByOrderIdOrderByStepOrderAsc(String orderId);
    List<OrderTrackingEvent> findByOrderIdInOrderByStepOrderAsc(List<String> orderIds);
}
