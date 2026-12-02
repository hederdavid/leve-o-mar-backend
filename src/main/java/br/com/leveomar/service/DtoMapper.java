package br.com.leveomar.service;

import br.com.leveomar.domain.*;
import br.com.leveomar.dto.AuthDtos.*;
import br.com.leveomar.dto.BeachDtos.*;
import br.com.leveomar.dto.OrderDtos.*;
import br.com.leveomar.dto.ProductDtos.*;
import br.com.leveomar.dto.ReviewDtos.ReviewResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DtoMapper {

    private final ObjectMapper objectMapper;

    public DtoMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<String> parseStringList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return List.of();
        }
    }

    public String toJson(List<String> list) {
        try {
            return objectMapper.writeValueAsString(list == null ? List.of() : list);
        } catch (Exception ex) {
            return "[]";
        }
    }

    public AddressResponse toAddressResponse(UserAddress a) {
        return new AddressResponse(
                a.getId(), a.getLabel(), a.isDefault(), a.getCep(),
                a.getStreet(), a.getNumber(), a.getComplement(),
                a.getNeighborhood(), a.getCity(), a.getState()
        );
    }

    public BadgeResponse toBadgeResponse(UserBadge b) {
        return new BadgeResponse(b.getId(), b.getTitle(), b.getDescription(), b.getCategory(), b.getUnlockedAt());
    }

    public BeachResponse toBeachResponse(Beach b) {
        return new BeachResponse(
                b.getId(), b.getName(), b.getSlug(), b.getCity(), b.getState(), b.getUf(), b.getRegion(),
                new CoordinatesDto(b.getLat(), b.getLng()),
                b.getWaterType(), b.getHeadline(), b.getDescription(), b.getHistory(),
                parseStringList(b.getCuriositiesJson()),
                b.getCoverImage(),
                parseStringList(b.getGalleryImagesJson()),
                new BeachSensoryDto(b.getWaterColor(), b.getSandTexture(), parseStringList(b.getAromaProfileJson()), b.getTemperatureAvg()),
                b.isFeatured(), b.isActive()
        );
    }

    public ProductResponse toProductResponse(Product p) {
        return new ProductResponse(
                p.getId(), p.getBeachId(), p.getProductType(), p.getBeachName(),
                p.getCity(), p.getState(), p.getUf(), p.getRegion(), p.getWaterType(),
                p.getCategoryTag(), p.getHighlightTag(),
                new CoordinatesDto(p.getLat(), p.getLng()),
                p.getName(), p.getSlug(), p.getTagline(),
                p.getPrice(), p.getOriginalPrice(), p.getVolume(), p.getGlassFinish(),
                p.getEditionNumber(), p.getTotalBatchQuantity(), p.getStock(),
                p.getRating().doubleValue(), p.getReviewCount(),
                p.isLimitedEdition(), p.isBestSeller(), p.isNewRelease(),
                new SensoryNotesDto(p.getSensoryTop(), p.getSensoryHeart(), p.getSensoryBase()),
                new SandDetailsDto(p.getSandOrigin(), p.getSandColor(), p.getSandGranulometry(), p.getSandCollectionDate()),
                p.getStory(), p.getBottleImage(),
                new ProductImagesDto(p.getImgPrimary(), p.getImgSecondary(), p.getImgSensory(), p.getImgLabelCloseup()),
                p.getModel3dUrl(),
                new ProductDimensionsDto(p.getHeightCm(), p.getDiameterCm(), p.getWeightGrams()),
                p.isActive()
        );
    }

    public ReviewResponse toReviewResponse(Review r) {
        return new ReviewResponse(
                r.getId(), r.getProductId(), r.getAuthor(), r.getCity(), r.getUf(),
                r.getRating(), r.getTitle(), r.getComment(), r.getCreatedAt(),
                r.isVerifiedPurchase(), r.getLikesCount()
        );
    }

    public OrderResponse toOrderResponse(
            Order o,
            List<OrderItem> items,
            OrderPayment payment,
            List<OrderTrackingEvent> events,
            List<BottleCertificate> certs
    ) {
        List<OrderItemResponse> itemDtos = items.stream().map(it -> {
            Product prod = it.getProduct();
            ProductResponse prodDto = toProductResponse(prod);
            if (it.isBundleItem()) {
                prodDto = new ProductResponse(
                        prodDto.id(), prodDto.beachId(), prodDto.productType(), prodDto.beachName(),
                        prodDto.city(), prodDto.state(), prodDto.uf(), prodDto.region(), prodDto.waterType(),
                        prodDto.categoryTag(), prodDto.highlightTag(), prodDto.coordinates(),
                        prodDto.name(), prodDto.slug(), prodDto.tagline(),
                        it.getUnitPrice(), prodDto.originalPrice(), prodDto.volume(), prodDto.glassFinish(),
                        prodDto.editionNumber(), prodDto.totalBatchQuantity(), prodDto.stock(),
                        prodDto.rating(), prodDto.reviewCount(), prodDto.isLimitedEdition(),
                        prodDto.isBestSeller(), prodDto.isNewRelease(), prodDto.sensoryNotes(),
                        prodDto.sandDetails(), prodDto.story(), prodDto.bottleImage(), prodDto.images(),
                        prodDto.model3dUrl(), prodDto.dimensions(), prodDto.active()
                );
            }
            CartCustomizationDto cust = new CartCustomizationDto(
                    it.getGiftMessage(), it.getRecipientName(), it.getDedicationText(),
                    it.isIncludeCollectorCertificate(), it.getGlassType(), it.getFontStyle(),
                    it.getCorkType(), it.getWaxSealColor()
            );
            return new OrderItemResponse(it.getId(), prodDto, it.getQuantity(), it.getUnitPrice(), it.isBundleItem(), cust, it.getAddedAt());
        }).toList();

        OrderPaymentResponse paymentDto = payment == null ? null : new OrderPaymentResponse(
                payment.getId(), payment.getMethod(), payment.getStatus(),
                payment.getCardBrand(), payment.getCardLast4(), payment.getInstallments(),
                payment.getAuthProtocol(), payment.getIntegrityHash(),
                payment.getPixCode(), payment.getBoletoBarcode(), payment.getSimulatedAt()
        );

        List<TrackingEventResponse> eventDtos = events.stream().map(e -> new TrackingEventResponse(
                e.getPhase(), e.getTitle(), e.getDescription(), e.getLocation(),
                (e.getLat() != null && e.getLng() != null) ? new CoordinatesDto(e.getLat(), e.getLng()) : null,
                e.getTimestamp(), e.isCompleted(), e.isCurrent()
        )).toList();

        List<BottleCertificateResponse> certDtos = certs.stream().map(c -> new BottleCertificateResponse(
                c.getId(), c.getCertificateNumber(), c.getBeachName(), c.getState(),
                new CoordinatesDto(c.getLat(), c.getLng()),
                c.getCollectionDate(), c.getBatchNumber(), c.getWaterTone(),
                c.getTideCondition(), c.getDedicationText(), c.getCuratorSignature()
        )).toList();

        return new OrderResponse(
                o.getId(), o.getOrderNumber(), o.getTrackingCode(),
                new CustomerInfoDto(o.getCustomerName(), o.getCustomerEmail(), o.getCustomerPhone(), o.getCustomerCpf()),
                new CustomerAddressDto(o.getShipCep(), o.getShipStreet(), o.getShipNumber(), o.getShipComplement(), o.getShipNeighborhood(), o.getShipCity(), o.getShipState()),
                itemDtos,
                new ShippingOptionDto(o.getShippingOptionId(), o.getShippingOptionName(), o.getShippingCarrier(), o.getShippingTotal(), o.getShippingEstimatedDays(), o.isShippingFragileProtected()),
                o.getPaymentMethod(),
                paymentDto,
                o.getSubtotal(), o.getShippingTotal(), o.getCouponCode(),
                o.getCouponDiscount(), o.getPixDiscount(), o.getDiscount(), o.getTotal(),
                o.getStatus(), o.getCreatedAt(), o.getEstimatedDeliveryDate(), o.getQrCodePix(),
                eventDtos, certDtos
        );
    }
}
