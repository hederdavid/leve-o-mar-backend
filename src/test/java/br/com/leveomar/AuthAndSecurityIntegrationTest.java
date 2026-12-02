package br.com.leveomar;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthAndSecurityIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldRegisterLoginAndEnforceRbacAndOwnership() throws Exception {
        String email = "colecionador-" + UUID.randomUUID() + "@teste.com.br";
        String registerJson = objectMapper.writeValueAsString(Map.of(
                "name", "João das Ondas",
                "email", email,
                "password", "SenhaSegura123",
                "phone", "(71) 99999-1111",
                "cpf", "123.456.789-00"
        ));

        var regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.user.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.user.collectorTier").value("Explorador da Areia"))
                .andReturn();

        JsonNode regNode = objectMapper.readTree(regRes.getResponse().getContentAsString());
        String userToken = regNode.get("token").asText();

        // Duplicate email returns 409
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isConflict());

        // Invalid password returns 401
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", "WrongPass"))))
                .andExpect(status().isUnauthorized());

        // /auth/me works with JWT
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("João das Ondas"));

        // Customer cannot access admin endpoints (403)
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // Unauthenticated cannot access admin or /orders/me (401)
        mockMvc.perform(get("/api/v1/admin/dashboard"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/orders/me"))
                .andExpect(status().isUnauthorized());

        // Admin can access /admin/dashboard (200)
        String adminToken = loginAndGetToken("admin@leveomar.com.br", "Admin@123");
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts", greaterThanOrEqualTo(11)));

        // Customer cannot read another user's order (403)
        mockMvc.perform(get("/api/v1/orders/order-101")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // Address CRUD for customer
        String addrBody = objectMapper.writeValueAsString(Map.of(
                "label", "Casa",
                "isDefault", true,
                "cep", "40140-130",
                "street", "Av Oceânica",
                "number", "100",
                "neighborhood", "Barra",
                "city", "Salvador",
                "state", "BA"
        ));
        mockMvc.perform(post("/api/v1/users/me/addresses")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addrBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.city").value("Salvador"));
    }
}
