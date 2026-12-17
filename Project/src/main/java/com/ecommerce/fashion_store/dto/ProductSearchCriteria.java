package com.ecommerce.fashion_store.dto;

import java.math.BigDecimal;

// Everything a customer can filter by. A field left null means: do not filter on it.
public record ProductSearchCriteria(
        Long categoryId,
        String name,
        String size,
        String colour,
        BigDecimal minPrice,
        BigDecimal maxPrice) {
}
