package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// POST and PUT: every field is required, so we use @NotBlank / @NotNull.
public record BookRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        @NotNull(message = "Pages is required")
        @Min(value = 1, message = "Pages must be at least 1")
        @Max(value = 5000, message = "Pages must be at most 5000")
        Integer pages) {
}
