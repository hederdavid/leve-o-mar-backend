package br.com.leveomar.controller;

import br.com.leveomar.dto.OrderDtos.OrderResponse;
import br.com.leveomar.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tracking")
public class TrackingController {

    private final OrderService orderService;

    public TrackingController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{code}")
    public OrderResponse track(@PathVariable String code) {
        return orderService.getByTrackingCode(code);
    }
}
