package com.pricekhoj.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.pricekhoj.domain.Dtos.BasketOption;
import com.pricekhoj.domain.Dtos.SearchResponse;

@SpringBootTest
@ActiveProfiles("dev")
class DemoProfileIsolationTest {
    @Autowired private ProductService products;

    @Test void devProfileReturnsFixtureOffersExplicitlyMarkedAsDemo() {
        SearchResponse result = products.search("mustard oil", "110001");

        assertTrue(result.demo());
        assertEquals("DEVELOPMENT_FIXTURE", result.dataSource());
        assertEquals("DEMO_RESULTS", result.status());
        assertFalse(result.products().isEmpty());
        assertTrue(result.products().stream().flatMap(product -> product.offers().stream())
            .allMatch(offer -> offer.dataStatus().startsWith("DEMO") || offer.dataStatus().equals("STALE_DEMO")));
        assertTrue(products.product("p-mustard").isPresent());
        assertTrue(products.basketComparison().stream().allMatch(BasketOption::demo));
    }
}
