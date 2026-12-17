package com.ecommerce.fashion_store.dto;

import org.springframework.data.domain.Page;

import java.util.List;

// The shape of every paged answer: the items, plus where we are in the list.
public record PageResponseDTO<T>(
        List<T> content,
        int page,
        int pageSize,
        long totalElements,
        int totalPages) {

    public static <T> PageResponseDTO<T> of(Page<T> page) {
        return new PageResponseDTO<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
