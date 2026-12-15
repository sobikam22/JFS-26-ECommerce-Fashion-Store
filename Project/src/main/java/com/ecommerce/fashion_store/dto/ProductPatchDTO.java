package com.ecommerce.fashion_store.dto;

import jakarta.validation.constraints.Size;

// PATCH = change only what is sent. A field left out (null) stays as it is.
public record ProductPatchDTO(
        @Size(max = 150, message = "Name must be at most 150 characters")
        String name,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        Long categoryId,

        // false hides the product from customers, true brings it back.
        Boolean active) {
}
