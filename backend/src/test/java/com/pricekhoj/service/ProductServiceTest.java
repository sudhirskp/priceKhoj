package com.pricekhoj.service;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.pricekhoj.domain.Dtos;

class ProductServiceTest {
    private final ProductService service=new ProductService();
    @Test void normalizesHindiSynonym(){assertEquals("mustard oil",service.normalize("सरसों का तेल"));}
    @Test void convertsHalfLitreUnitPrice(){assertEquals(new BigDecimal("190.00"),service.unitPrice(new BigDecimal("95.00"),new BigDecimal("500"),"ml"));}
    @Test void searchesMustardOil(){Dtos.SearchResponse r=service.search("mustard oil","New Delhi 110001");assertTrue(r.resultCount()>0);assertTrue(r.products().stream().anyMatch(p->p.name().toLowerCase().contains("mustard")));}
}
