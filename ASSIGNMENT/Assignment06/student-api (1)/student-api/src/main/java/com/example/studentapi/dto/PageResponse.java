package com.example.studentapi.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Stable pagination envelope (avoids serialising Spring's PageImpl directly). */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponse<T> from(Page<T> p) {
        return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
}
