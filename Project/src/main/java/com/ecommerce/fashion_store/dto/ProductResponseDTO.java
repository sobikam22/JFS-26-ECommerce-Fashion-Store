package com.ecommerce.fashion_store.dto;

import java.util.List;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        Long categoryId,
        String categoryName,
        boolean active,
        List<VariantResponseDTO> variants) {
}
