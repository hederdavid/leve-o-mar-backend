package br.com.leveomar.dto;

import br.com.leveomar.domain.OrderStatus;
import br.com.leveomar.domain.PaymentMethod;
import br.com.leveomar.domain.PaymentStatus;
import br.com.leveomar.domain.TrackingPhase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class OrderDtos {
    private OrderDtos() {}

    public record ShippingOptionDto(
            String id,
            String name,
            String carrier,
            BigDecimal price,
            int estimatedDays,
            boolean isFragileProtected
    ) {}

    public record ShippingAddressInfoDto(
            String cep,
            String street,
            String neighborhood,
            String city,
            String state
    ) {}

    public record ShippingCalculationResponse(
            ShippingAddressInfoDto address,
            List<ShippingOptionDto> options
    ) {}

    public record CouponValidationResponse(
            String code,
            String description,
            BigDecimal discountPercent,
            BigDecimal discountAmount,
            boolean valid
    ) {}

    public record CartCustomizationDto(
            String giftMessage,
            String recipientName,
            String dedicationText,
            Boolean includeCollectorCertificate,
            String glassType,
            String fontStyle,
            String corkType,
            String waxSealColor
    ) {}

    public record CreateOrderItemRequest(
            @NotBlank String productId,
            @Min(1) int quantity,
            boolean isBundleItem,
            CartCustomizationDto customization
    ) {}

    public record CustomerInfoDto(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank String phone,
            @NotBlank String cpf
    ) {}

    public record CustomerAddressDto(
            @NotBlank String cep,
            @NotBlank String street,
            @NotBlank String number,
            String complement,
            @NotBlank String neighborhood,
            @NotBlank String city,
            @NotBlank String state
    ) {}

    public record PaymentDetailsRequest(
            String cardBrand,
            String cardLast4,
            @Min(1) @Max(6) Integer installments,
            String authProtocol
    ) {}

    public record CreateOrderRequest(
            @NotNull @Valid CustomerInfoDto customer,
            @NotNull @Valid CustomerAddressDto shippingAddress,
            @NotEmpty @Valid List<CreateOrderItemRequest> items,
            @NotBlank String shippingOptionId,
            @NotNull PaymentMethod paymentMethod,
            String couponCode,
            @Valid PaymentDetailsRequest paymentDetails
    ) {}

    public record OrderItemResponse(
            String id,
            ProductDtos.ProductResponse product,
            int quantity,
            BigDecimal unitPrice,
            boolean isBundleItem,
            CartCustomizationDto customization,
            Instant addedAt
    ) {}

    public record OrderPaymentResponse(
            String id,
            PaymentMethod method,
            PaymentStatus status,
            String cardBrand,
            String cardLast4,
            Integer installments,
            String authProtocol,
            String integrityHash,
            String pixCode,
            String boletoBarcode,
            Instant simulatedAt
    ) {}

    public record TrackingEventResponse(
            TrackingPhase phase,
            String title,
            String description,
            String location,
            BeachDtos.CoordinatesDto coordinates,
            String timestamp,
            boolean isCompleted,
            boolean isCurrent
    ) {}

    public record BottleCertificateResponse(
            String id,
            String certificateNumber,
            String beachName,
            String state,
            BeachDtos.CoordinatesDto coordinates,
            String collectionDate,
            String batchNumber,
            String waterTone,
            String tideCondition,
            String dedicationText,
            String curatorSignature
    ) {}

    public record OrderResponse(
            String id,
            String orderNumber,
            String trackingCode,
            CustomerInfoDto customer,
            CustomerAddressDto shippingAddress,
            List<OrderItemResponse> items,
            ShippingOptionDto shippingOption,
            PaymentMethod paymentMethod,
            OrderPaymentResponse payment,
            BigDecimal subtotal,
            BigDecimal shippingTotal,
            String couponCode,
            BigDecimal couponDiscount,
            BigDecimal pixDiscount,
            BigDecimal discount,
            BigDecimal total,
            OrderStatus status,
            Instant createdAt,
            Instant estimatedDeliveryDate,
            String qrCodePix,
            List<TrackingEventResponse> trackingEvents,
            List<BottleCertificateResponse> certificates
    ) {}

    public record AdvanceTrackingRequest(String location, String customDescription) {}

    public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {}
}
