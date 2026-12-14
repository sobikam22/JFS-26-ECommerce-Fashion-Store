package com.ecommerce.fashion_store.dto;

import java.math.BigDecimal;

public record VariantResponseDTO(Long id, String sku, String size, String colour, BigDecimal price, int stockQty) {
}
