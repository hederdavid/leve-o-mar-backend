package br.com.leveomar.controller;

import br.com.leveomar.dto.OrderDtos.CreateOrderRequest;
import br.com.leveomar.dto.OrderDtos.OrderResponse;
import br.com.leveomar.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal UserDetails principal
    ) {
        String userId = principal != null ? principal.getUsername() : null;
        return orderService.createOrder(request, userId);
    }

    @GetMapping("/me")
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal UserDetails principal) {
        return orderService.getMyOrders(principal.getUsername());
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails principal
    ) {
        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return orderService.getOrderByIdForUser(id, principal.getUsername(), isAdmin);
    }
}
