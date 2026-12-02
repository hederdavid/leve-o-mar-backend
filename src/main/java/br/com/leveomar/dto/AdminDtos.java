package br.com.leveomar.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class AdminDtos {
    private AdminDtos() {}

    public record DashboardSummaryResponse(
            BigDecimal totalRevenue,
            long totalOrders,
            long totalCustomers,
            long totalProducts,
            long totalNewsletterSubscribers,
            Map<String, Long> ordersByStatus,
            List<ProductDtos.ProductResponse> lowStockProducts
    ) {}

    public record AdminCouponRequest(
            @NotBlank String code,
            @NotBlank String description,
            @NotNull @DecimalMin("1.0") @DecimalMax("90.0") BigDecimal discountPercent,
            BigDecimal minOrderValue,
            Integer maxUses,
            Instant expiresAt,
            Boolean active
    ) {}

    public record CouponResponse(
            String id,
            String code,
            String description,
            BigDecimal discountPercent,
            BigDecimal minOrderValue,
            Integer maxUses,
            int usedCount,
            Instant expiresAt,
            boolean active
    ) {}

    public record NewsletterSubscribeRequest(
            @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email
    ) {}

    public record NewsletterSubscriberResponse(
            String id,
            String email,
            Instant subscribedAt
    ) {}

    public record AdminUserSummaryResponse(
            String id,
            String name,
            String email,
            String phone,
            String role,
            Instant createdAt,
            long ordersCount
    ) {}

    public record UploadResponse(String url, String filename) {}
}
