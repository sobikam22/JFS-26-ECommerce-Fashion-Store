package com.ecommerce.fashion_store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// The SKU is the variant's identity, so it is not editable. Stock has its own endpoint.
public record VariantUpdateDTO(
        @NotBlank(message = "Size is required")
        @Size(max = 10, message = "Size must be at most 10 characters")
        String size,

        @NotBlank(message = "Colour is required")
        @Size(max = 30, message = "Colour must be at most 30 characters")
        String colour,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price) {
}
