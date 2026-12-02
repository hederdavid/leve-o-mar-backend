package br.com.leveomar.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public final class ReviewDtos {
    private ReviewDtos() {}

    public record ReviewResponse(
            String id,
            String productId,
            String author,
            String city,
            String uf,
            int rating,
            String title,
            String comment,
            String createdAt,
            boolean isVerifiedPurchase,
            int likesCount
    ) {}

    public record ReviewStatsResponse(
            double averageRating,
            long totalReviews,
            Map<Integer, Integer> ratingDistribution
    ) {}

    public record CreateReviewRequest(
            @NotBlank(message = "Nome do autor é obrigatório.") String author,
            @NotBlank(message = "Cidade é obrigatória.") String city,
            @NotBlank(message = "UF é obrigatória.") String uf,
            @Min(1) @Max(5) int rating,
            String title,
            @NotBlank(message = "Comentário é obrigatório.") String comment
    ) {}
}
