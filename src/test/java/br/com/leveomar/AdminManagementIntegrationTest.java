package br.com.leveomar;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminManagementIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldManageProductsBeachesCouponsTrackingAndNewsletter() throws Exception {
        String adminToken = loginAndGetToken("admin@leveomar.com.br", "Admin@123");
        String suffix = UUID.randomUUID().toString().substring(0, 6);

        // Create beach
        String beachJson = objectMapper.writeValueAsString(Map.ofEntries(
                Map.entry("name", "Praia Teste " + suffix),
                Map.entry("slug", "praia-teste-" + suffix),
                Map.entry("city", "Ilhéus"),
                Map.entry("state", "Bahia"),
                Map.entry("uf", "BA"),
                Map.entry("region", "Nordeste"),
                Map.entry("lat", -14.79),
                Map.entry("lng", -39.04),
                Map.entry("waterType", "Mar Calmo & Cristalino"),
                Map.entry("headline", "Praia de teste"),
                Map.entry("description", "Descrição da praia de teste"),
                Map.entry("history", "História da praia"),
                Map.entry("curiosities", List.of("Curiosidade 1")),
                Map.entry("coverImage", "/images/products/maragogi.jpg"),
                Map.entry("galleryImages", List.of("/images/products/maragogi.jpg")),
                Map.entry("waterColor", "Turquesa"),
                Map.entry("sandTexture", "Fina"),
                Map.entry("aromaProfile", List.of("Brisa")),
                Map.entry("temperatureAvg", "27°C"),
                Map.entry("featured", false),
                Map.entry("active", true)
        ));

        var beachRes = mockMvc.perform(post("/api/v1/admin/beaches")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(beachJson))
                .andExpect(status().isCreated())
                .andReturn();
        String beachId = objectMapper.readTree(beachRes.getResponse().getContentAsString()).get("id").asText();

        // Create product linked to new beach
        String prodJson = objectMapper.writeValueAsString(Map.ofEntries(
                Map.entry("beachId", beachId),
                Map.entry("productType", "BOTTLE"),
                Map.entry("beachName", "Praia Teste " + suffix),
                Map.entry("city", "Ilhéus"),
                Map.entry("state", "Bahia"),
                Map.entry("uf", "BA"),
                Map.entry("region", "Nordeste"),
                Map.entry("waterType", "Mar Calmo & Cristalino"),
                Map.entry("categoryTag", "TESTE"),
                Map.entry("highlightTag", "✦ Novo"),
                Map.entry("lat", -14.79),
                Map.entry("lng", -39.04),
                Map.entry("name", "Garrafa Teste " + suffix),
                Map.entry("slug", "garrafa-teste-" + suffix),
                Map.entry("tagline", "Tagline teste"),
                Map.entry("price", 95.00),
                Map.entry("volume", "500ml"),
                Map.entry("glassFinish", "Vidro Cristalino Lapidado"),
                Map.entry("editionNumber", "09/2026"),
                Map.entry("totalBatchQuantity", 100),
                Map.entry("stock", 10),
                Map.entry("isLimitedEdition", false),
                Map.entry("isBestSeller", false),
                Map.entry("isNewRelease", true),
                Map.entry("sensoryTop", "Brisa"),
                Map.entry("sensoryHeart", "Sal"),
                Map.entry("sensoryBase", "Areia"),
                Map.entry("sandOrigin", "Ilhéus"),
                Map.entry("sandColor", "Dourada"),
                Map.entry("sandGranulometry", "Fina"),
                Map.entry("sandCollectionDate", "2026"),
                Map.entry("story", "História"),
                Map.entry("bottleImage", "/images/products/maragogi.jpg"),
                Map.entry("heightCm", 24.5),
                Map.entry("diameterCm", 7.8),
                Map.entry("weightGrams", 600)
        ));

        var prodRes = mockMvc.perform(post("/api/v1/admin/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(prodJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stock").value(10))
                .andReturn();
        String prodId = objectMapper.readTree(prodRes.getResponse().getContentAsString()).get("id").asText();

        // Update stock
        mockMvc.perform(patch("/api/v1/admin/products/" + prodId + "/stock")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("stock", 25))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(25));

        // Create and validate coupon
        String couponCode = "PRAIA" + suffix.toUpperCase();
        mockMvc.perform(post("/api/v1/admin/coupons")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", couponCode,
                                "description", "Cupom teste",
                                "discountPercent", 15,
                                "active", true
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/coupons/validate")
                        .param("code", couponCode)
                        .param("subtotal", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountAmount").value(15.0));

        // Create an order and advance its tracking phase
        String freshOrderJson = objectMapper.writeValueAsString(Map.of(
                "customer", Map.of("name", "Admin Test", "email", "admin-test-" + suffix + "@teste.com.br", "phone", "7199999999", "cpf", "11122233344"),
                "shippingAddress", Map.of("cep", "40140-130", "street", "Av Oceânica", "number", "10", "neighborhood", "Barra", "city", "Salvador", "state", "BA"),
                "items", List.of(Map.of("productId", prodId, "quantity", 1, "isBundleItem", false)),
                "shippingOptionId", "pac-seguro",
                "paymentMethod", "CREDIT_CARD"
        ));
        var freshOrderRes = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(freshOrderJson))
                .andExpect(status().isCreated())
                .andReturn();
        String freshOrderId = objectMapper.readTree(freshOrderRes.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/admin/orders/" + freshOrderId + "/tracking/advance")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PREPARING_BOTTLE"));

        // Newsletter subscribe & admin list
        String newsEmail = "news-" + suffix + "@teste.com.br";
        mockMvc.perform(post("/api/v1/newsletter/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", newsEmail))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/admin/newsletter")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email", hasItem(newsEmail)));

        // Deactivate test product & beach cleanly
        mockMvc.perform(delete("/api/v1/admin/products/" + prodId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/admin/beaches/" + beachId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }
}
