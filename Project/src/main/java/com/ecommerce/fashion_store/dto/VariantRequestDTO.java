package com.ecommerce.fashion_store.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record VariantRequestDTO(
        @NotBlank(message = "SKU is required")
        @Size(max = 40, message = "SKU must be at most 40 characters")
        String sku,

        @NotBlank(message = "Size is required")
        @Size(max = 10, message = "Size must be at most 10 characters")
        String size,

        @NotBlank(message = "Colour is required")
        @Size(max = 30, message = "Colour must be at most 30 characters")
        String colour,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity cannot be negative")
        Integer stockQty) {
}
