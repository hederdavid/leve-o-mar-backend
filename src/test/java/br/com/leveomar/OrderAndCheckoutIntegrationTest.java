package br.com.leveomar;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderAndCheckoutIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldCreateOrderWithExactTotalsMultipleCustomizationsStockDecrementAndTracking() throws Exception {
        String email = "comprador-" + UUID.randomUUID() + "@teste.com.br";
        var regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Pedro Marítimo",
                                "email", email,
                                "password", "Senha123",
                                "phone", "(71) 99999-2222",
                                "cpf", "222.333.444-55"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();

        // Check initial stock of arraial-do-cabo
        var beforeProdRes = mockMvc.perform(get("/api/v1/products/arraial-do-cabo"))
                .andExpect(status().isOk())
                .andReturn();
        int initialStock = objectMapper.readTree(beforeProdRes.getResponse().getContentAsString()).get("stock").asInt();

        // Order two different customizations of the SAME product (arraial-do-cabo: R$ 84.90 each = 169.80)
        // With MAR10 (10% = 16.98) -> base after coupon = 152.82
        // With PIX (5% = 7.64) -> total discount = 24.62 -> PAC >= 79.90 is FREE -> total = 145.18
        String orderBody = objectMapper.writeValueAsString(Map.of(
                "customer", Map.of(
                        "name", "Pedro Marítimo",
                        "email", email,
                        "phone", "(71) 99999-2222",
                        "cpf", "222.333.444-55"
                ),
                "shippingAddress", Map.of(
                        "cep", "40140-130",
                        "street", "Avenida Oceânica",
                        "number", "100",
                        "complement", "Casa",
                        "neighborhood", "Barra",
                        "city", "Salvador",
                        "state", "BA"
                ),
                "items", List.of(
                        Map.of(
                                "productId", "arraial-do-cabo",
                                "quantity", 1,
                                "isBundleItem", false,
                                "customization", Map.of(
                                        "glassType", "Cristal Lapidado",
                                        "dedicationText", "Dedicatória 1",
                                        "waxSealColor", "#D4AF37"
                                )
                        ),
                        Map.of(
                                "productId", "arraial-do-cabo",
                                "quantity", 1,
                                "isBundleItem", false,
                                "customization", Map.of(
                                        "glassType", "Fosco Sea Glass",
                                        "dedicationText", "Dedicatória 2",
                                        "waxSealColor", "#0B3C5D"
                                )
                        )
                ),
                "shippingOptionId", "pac-seguro",
                "paymentMethod", "PIX",
                "couponCode", "MAR10",
                "paymentDetails", Map.of("authProtocol", "AUTH-3DS-123456-BR")
        ));

        var orderRes = mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(169.80))
                .andExpect(jsonPath("$.couponDiscount").value(16.98))
                .andExpect(jsonPath("$.pixDiscount").value(7.64))
                .andExpect(jsonPath("$.shippingTotal").value(0.00))
                .andExpect(jsonPath("$.total").value(145.18))
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.trackingEvents", hasSize(6)))
                .andExpect(jsonPath("$.certificates", hasSize(2)))
                .andExpect(jsonPath("$.payment.status").value("SIMULATED_APPROVED"))
                .andReturn();

        JsonNode orderJson = objectMapper.readTree(orderRes.getResponse().getContentAsString());
        String trackingCode = orderJson.get("trackingCode").asText();

        // Stock decremented by 2
        var afterProdRes = mockMvc.perform(get("/api/v1/products/arraial-do-cabo"))
                .andExpect(status().isOk())
                .andReturn();
        int afterStock = objectMapper.readTree(afterProdRes.getResponse().getContentAsString()).get("stock").asInt();
        assertEquals(initialStock - 2, afterStock);

        // Public tracking endpoint finds the order
        mockMvc.perform(get("/api/v1/tracking/" + trackingCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trackingCode").value(trackingCode));

        // User sees order in /orders/me and stamp in /users/me/passport
        mockMvc.perform(get("/api/v1/orders/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trackingCode").value(trackingCode));

        mockMvc.perform(get("/api/v1/users/me/passport")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.collectedCount").value(1));

        // Stock overflow rejected cleanly
        String excessiveOrder = objectMapper.writeValueAsString(Map.of(
                "customer", Map.of("name", "Teste", "email", email, "phone", "7199999999", "cpf", "11122233344"),
                "shippingAddress", Map.of("cep", "40140-130", "street", "Rua A", "number", "1", "neighborhood", "Centro", "city", "Salvador", "state", "BA"),
                "items", List.of(Map.of("productId", "arraial-do-cabo", "quantity", 9999, "isBundleItem", false)),
                "shippingOptionId", "sedex-expresso",
                "paymentMethod", "CREDIT_CARD"
        ));
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(excessiveOrder))
                .andExpect(status().isUnprocessableEntity());
    }
}
