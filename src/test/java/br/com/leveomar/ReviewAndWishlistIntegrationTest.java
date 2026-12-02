package br.com.leveomar;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReviewAndWishlistIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldCreateReviewUpdateStatsAndToggleWishlist() throws Exception {
        String demoToken = loginAndGetToken("marina.navegante@exemplo.com.br", "Marina@123");

        String reviewJson = objectMapper.writeValueAsString(Map.of(
                "author", "Marina Costa",
                "city", "Salvador",
                "uf", "BA",
                "rating", 5,
                "title", "Lembrança perfeita",
                "comment", "A garrafa de Maragogi é idêntica às águas das galés!"
        ));

        mockMvc.perform(post("/api/v1/products/maragogi/reviews")
                        .header("Authorization", "Bearer " + demoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isVerifiedPurchase").value(true))
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(get("/api/v1/products/maragogi/reviews/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReviews", greaterThanOrEqualTo(3)));

        mockMvc.perform(post("/api/v1/wishlist/jericoacoara")
                        .header("Authorization", "Bearer " + demoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].productId", hasItem("jericoacoara")));

        mockMvc.perform(delete("/api/v1/wishlist/jericoacoara")
                        .header("Authorization", "Bearer " + demoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].productId", not(hasItem("jericoacoara"))));
    }
}
