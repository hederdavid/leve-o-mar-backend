package br.com.leveomar.controller;

import br.com.leveomar.dto.OrderDtos.CouponValidationResponse;
import br.com.leveomar.service.CouponService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping("/validate")
    public CouponValidationResponse validate(
            @RequestParam String code,
            @RequestParam(defaultValue = "0") BigDecimal subtotal
    ) {
        return couponService.validateCoupon(code, subtotal);
    }
}
