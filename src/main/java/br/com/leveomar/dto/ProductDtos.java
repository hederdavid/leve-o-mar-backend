package br.com.leveomar.dto;

import br.com.leveomar.domain.ProductType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public final class ProductDtos {
    private ProductDtos() {}

    public record SensoryNotesDto(String top, String heart, String base) {}

    public record SandDetailsDto(String origin, String color, String granulometry, String collectionDate) {}

    public record ProductImagesDto(String primary, String secondary, String sensory, String labelCloseup) {}

    public record ProductDimensionsDto(double heightCm, double diameterCm, int weightGrams) {}

    public record ProductResponse(
            String id,
            String beachId,
            ProductType productType,
            String beachName,
            String city,
            String state,
            String uf,
            String region,
            String waterType,
            String categoryTag,
            String highlightTag,
            BeachDtos.CoordinatesDto coordinates,
            String name,
            String slug,
            String tagline,
            BigDecimal price,
            BigDecimal originalPrice,
            String volume,
            String glassFinish,
            String editionNumber,
            int totalBatchQuantity,
            int stock,
            double rating,
            int reviewCount,
            boolean isLimitedEdition,
            boolean isBestSeller,
            boolean isNewRelease,
            SensoryNotesDto sensoryNotes,
            SandDetailsDto sandDetails,
            String story,
            String bottleImage,
            ProductImagesDto images,
            String model3dUrl,
            ProductDimensionsDto dimensions,
            boolean active
    ) {}

    public record ProductPageResponse(List<ProductResponse> products, long total) {}

    public record AdminProductRequest(
            @NotBlank String beachId,
            ProductType productType,
            @NotBlank String beachName,
            @NotBlank String city,
            @NotBlank String state,
            @NotBlank String uf,
            @NotBlank String region,
            @NotBlank String waterType,
            @NotBlank String categoryTag,
            @NotBlank String highlightTag,
            @NotNull Double lat,
            @NotNull Double lng,
            @NotBlank String name,
            String slug,
            @NotBlank String tagline,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            BigDecimal originalPrice,
            @NotBlank String volume,
            @NotBlank String glassFinish,
            @NotBlank String editionNumber,
            @Min(1) int totalBatchQuantity,
            @Min(0) int stock,
            boolean isLimitedEdition,
            boolean isBestSeller,
            boolean isNewRelease,
            @NotBlank String sensoryTop,
            @NotBlank String sensoryHeart,
            @NotBlank String sensoryBase,
            @NotBlank String sandOrigin,
            @NotBlank String sandColor,
            @NotBlank String sandGranulometry,
            @NotBlank String sandCollectionDate,
            @NotBlank String story,
            @NotBlank String bottleImage,
            String imgPrimary,
            String imgSecondary,
            String imgSensory,
            String imgLabelCloseup,
            String model3dUrl,
            double heightCm,
            double diameterCm,
            int weightGrams,
            Boolean active
    ) {}

    public record StockUpdateRequest(@Min(0) int stock) {}
}
