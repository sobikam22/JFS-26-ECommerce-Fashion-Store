package com.ecommerce.fashion_store.dto;

import java.math.BigDecimal;

public record OrderItemResponseDTO(
        Long id,
        Long variantId,
        String sku,
        String productName,
        Integer quantity,
        BigDecimal priceAtPurchase,
        BigDecimal subTotal) {
}
