package com.hcl.books.dto;

import com.fasterxml.jackson.annotation.JsonRootName;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "A book")
@JsonRootName("book")
public record BookResponse(
        @Schema(description = "Generated id", example = "1") Long id,
        @Schema(description = "Title", example = "Effective Java") String title,
        @Schema(description = "ISBN, stored without hyphens", example = "9780134685991") String isbn,
        @Schema(description = "Price", example = "899.00") BigDecimal price,
        @Schema(description = "Pages", example = "416") Integer pages,
        @Schema(description = "Id of the author this book belongs to", example = "1") Long authorId) {
}
