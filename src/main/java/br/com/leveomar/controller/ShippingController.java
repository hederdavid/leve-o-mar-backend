package br.com.leveomar.controller;

import br.com.leveomar.dto.OrderDtos.ShippingCalculationResponse;
import br.com.leveomar.service.ShippingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shipping")
public class ShippingController {

    private final ShippingService shippingService;

    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    @GetMapping("/calculate")
    public ShippingCalculationResponse calculate(@RequestParam String cep) {
        return shippingService.calculateByCep(cep);
    }
}
