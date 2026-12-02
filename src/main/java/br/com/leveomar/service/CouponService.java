package br.com.leveomar.service;

import br.com.leveomar.domain.Coupon;
import br.com.leveomar.dto.AdminDtos.AdminCouponRequest;
import br.com.leveomar.dto.AdminDtos.CouponResponse;
import br.com.leveomar.dto.OrderDtos.CouponValidationResponse;
import br.com.leveomar.exception.BusinessException;
import br.com.leveomar.exception.ConflictException;
import br.com.leveomar.exception.NotFoundException;
import br.com.leveomar.repository.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(String code, BigDecimal subtotal) {
        Coupon coupon = resolveValidCoupon(code, subtotal == null ? BigDecimal.ZERO : subtotal);
        BigDecimal discount = computeDiscount(coupon, subtotal == null ? BigDecimal.ZERO : subtotal);
        return new CouponValidationResponse(
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountPercent(),
                discount,
                true
        );
    }

    public Coupon resolveValidCoupon(String code, BigDecimal subtotal) {
        if (code == null || code.isBlank()) {
            throw new BusinessException("Informe o código do cupom.");
        }
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BusinessException("Cupom inválido ou não encontrado. Tente o código \"MAR10\"."));

        if (!coupon.isActive()) {
            throw new BusinessException("Este cupom não está mais ativo.");
        }
        if (coupon.getExpiresAt() != null && coupon.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Este cupom expirou.");
        }
        if (coupon.getMaxUses() != null && coupon.getUsedCount() >= coupon.getMaxUses()) {
            throw new BusinessException("Este cupom atingiu o limite máximo de usos.");
        }
        if (coupon.getMinOrderValue() != null && subtotal.compareTo(coupon.getMinOrderValue()) < 0) {
            throw new BusinessException("Valor mínimo do pedido para este cupom é R$ " + coupon.getMinOrderValue());
        }
        return coupon;
    }

    public BigDecimal computeDiscount(Coupon coupon, BigDecimal subtotal) {
        return subtotal.multiply(coupon.getDiscountPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> listAll() {
        return couponRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CouponResponse create(AdminCouponRequest req) {
        String code = req.code().trim().toUpperCase(Locale.ROOT);
        if (couponRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Já existe um cupom com o código: " + code);
        }
        Coupon c = new Coupon();
        applyRequest(c, req, code);
        return toResponse(couponRepository.save(c));
    }

    @Transactional
    public CouponResponse update(String id, AdminCouponRequest req) {
        Coupon c = couponRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cupom não encontrado."));
        String code = req.code().trim().toUpperCase(Locale.ROOT);
        couponRepository.findByCodeIgnoreCase(code).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ConflictException("Já existe outro cupom com o código: " + code);
            }
        });
        applyRequest(c, req, code);
        return toResponse(couponRepository.save(c));
    }

    @Transactional
    public void delete(String id) {
        if (!couponRepository.existsById(id)) {
            throw new NotFoundException("Cupom não encontrado.");
        }
        couponRepository.deleteById(id);
    }

    private void applyRequest(Coupon c, AdminCouponRequest req, String code) {
        c.setCode(code);
        c.setDescription(req.description().trim());
        c.setDiscountPercent(req.discountPercent());
        c.setMinOrderValue(req.minOrderValue() != null ? req.minOrderValue() : BigDecimal.ZERO);
        c.setMaxUses(req.maxUses());
        c.setExpiresAt(req.expiresAt());
        c.setActive(req.active() == null || req.active());
    }

    private CouponResponse toResponse(Coupon c) {
        return new CouponResponse(
                c.getId(), c.getCode(), c.getDescription(), c.getDiscountPercent(),
                c.getMinOrderValue(), c.getMaxUses(), c.getUsedCount(), c.getExpiresAt(), c.isActive()
        );
    }
}
