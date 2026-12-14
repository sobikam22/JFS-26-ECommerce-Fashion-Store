package com.ecommerce.fashion_store.dto;

import java.math.BigDecimal;

public record BestsellerDTO(String productName, int unitsSold, BigDecimal revenue) {
}
