package com.ecommerce.fashion_store.dto;

import jakarta.validation.constraints.NotBlank;

public record OrderStatusUpdateDTO(
        @NotBlank(message = "Status is required")
        String status) {
}
