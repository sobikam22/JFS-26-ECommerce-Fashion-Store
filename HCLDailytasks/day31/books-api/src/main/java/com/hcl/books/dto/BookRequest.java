package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Full book data, used by POST and PUT (every field is required)")
public record BookRequest(
        @Schema(description = "Book title", example = "Effective Java")
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @Schema(description = "ISBN-10 or ISBN-13 with a correct check digit (hyphens allowed)", example = "978-0-13-468599-1")
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,

        @Schema(description = "Price in rupees, greater than 0", example = "899.00")
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        @Schema(description = "Number of pages (1 to 5000)", example = "416")
        @NotNull(message = "Pages is required")
        @Min(value = 1, message = "Pages must be at least 1")
        @Max(value = 5000, message = "Pages must be at most 5000")
        Integer pages) {
}
