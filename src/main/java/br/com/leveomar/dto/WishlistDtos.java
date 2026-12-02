package br.com.leveomar.dto;

import java.math.BigDecimal;
import java.time.Instant;

public final class WishlistDtos {
    private WishlistDtos() {}

    public record WishlistItemResponse(
            String productId,
            String productSlug,
            String beachName,
            String state,
            String region,
            BigDecimal price,
            String imageUrl,
            String waterTone,
            Instant addedAt
    ) {}
}
