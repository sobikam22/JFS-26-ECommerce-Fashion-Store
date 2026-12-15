package com.ecommerce.fashion_store.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDTO(
        Long id,
        String customerEmail,
        String shippingAddress,
        String shippingMethod,
        BigDecimal shippingFee,
        BigDecimal totalAmount,
        String status,
        String paymentReference,
        LocalDateTime orderDate,
        LocalDateTime deliveredAt,
        List<OrderItemResponseDTO> orderItems) {
}
