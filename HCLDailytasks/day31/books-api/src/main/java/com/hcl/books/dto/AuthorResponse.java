package com.hcl.books.dto;

import com.fasterxml.jackson.annotation.JsonRootName;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "An author")
@JsonRootName("author")
public record AuthorResponse(
        @Schema(description = "Generated id", example = "1") Long id,
        @Schema(description = "Full name", example = "Joshua Bloch") String name,
        @Schema(description = "Contact email", example = "joshua@example.com") String email) {
}
