package br.com.leveomar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CatalogAndBeachIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldListFilterSortProductsAndBeaches() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", greaterThanOrEqualTo(8)))
                .andExpect(jsonPath("$.products[0].slug", not(emptyOrNullString())));

        mockMvc.perform(get("/api/v1/products")
                        .param("region", "Nordeste")
                        .param("sortBy", "price-asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[*].region", everyItem(equalTo("Nordeste"))));

        mockMvc.perform(get("/api/v1/products").param("search", "Noronha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[*].beachName", hasItem(containsString("Noronha"))));

        mockMvc.perform(get("/api/v1/products/slug/maragogi-al"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Garrafa Colecionável Maragogi"));

        mockMvc.perform(get("/api/v1/products/accessories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));

        mockMvc.perform(get("/api/v1/beaches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(10))));

        mockMvc.perform(get("/api/v1/beaches/slug/praia-do-espelho-ba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Praia do Espelho"));

        mockMvc.perform(get("/api/v1/products/nao-existe-999"))
                .andExpect(status().isNotFound());
    }
}
