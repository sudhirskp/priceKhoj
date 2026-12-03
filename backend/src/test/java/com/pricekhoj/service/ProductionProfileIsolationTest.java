package com.pricekhoj.service;

import static org.hamcrest.Matchers.empty;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pricekhoj.domain.Dtos.ProviderStatus;
import com.pricekhoj.domain.Dtos.SearchResponse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = {
    "spring.datasource.url=jdbc:h2:mem:pricekhoj-production-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.flyway.enabled=false",
    "pricekhoj.demo.enabled=false"
})
@ActiveProfiles("prod")
@AutoConfigureMockMvc
class ProductionProfileIsolationTest {
    @Autowired private ProductService products;
    @Autowired private MockMvc mockMvc;

    @Test void productionSearchDoesNotReturnFixtureProducts() {
        SearchResponse result = products.search("mustard oil", "110001");

        assertFalse(result.demo());
        assertEquals("NONE", result.dataSource());
        assertEquals("NO_AUTHORIZED_PROVIDER_DATA", result.status());
        assertTrue(result.products().isEmpty());
    }

    @Test void productionRegistryDoesNotClaimProvidersAreLive() {
        assertTrue(products.providers().stream().noneMatch(provider -> provider.status().equalsIgnoreCase("LIVE")));
        assertTrue(products.providers().stream().noneMatch(provider -> provider.id().equals("demo")));
    }

    @Test void productionEndpointsDoNotExposeFixtureCatalogOrBasket() throws Exception {
        mockMvc.perform(get("/api/v1/products/search").param("q", "mustard oil"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.products", empty()))
            .andExpect(jsonPath("$.dataSource").value("NONE"))
            .andExpect(jsonPath("$.status").value("NO_AUTHORIZED_PROVIDER_DATA"));
        mockMvc.perform(get("/api/v1/products/p-mustard")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/products/p-mustard/offers")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/products/suggestions").param("q", "mustard"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.suggestions", empty()));
        mockMvc.perform(post("/api/v1/basket/compare"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", empty()));
    }

    @Test void productionRegistryStatusesRemainUnavailableOrExternalOnly() {
        assertTrue(products.providers().stream().map(ProviderStatus::status)
            .allMatch(status -> status.equals("EXTERNAL_SEARCH_ONLY") || status.equals("INTEGRATION_UNAVAILABLE")));
    }
}
