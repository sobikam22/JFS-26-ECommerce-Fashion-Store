package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Partial book data, used by PATCH. Send only the fields to change (at least one).")
public record BookPatchRequest(
        @Schema(description = "New title (optional)", example = "Effective Java, 3rd Edition")
        @Size(max = 200, message = "Title must be at most 200 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
        String title,

        @Schema(description = "New ISBN (optional)", example = "9780134685991")
        @ValidIsbn
        String isbn,

        @Schema(description = "New price (optional)", example = "750.00")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        @Schema(description = "New page count (optional)", example = "420")
        @Min(value = 1, message = "Pages must be at least 1")
        @Max(value = 5000, message = "Pages must be at most 5000")
        Integer pages) {
}
