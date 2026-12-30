package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// PATCH: every field is optional, so there is NO @NotNull / @NotBlank here.
// Bean Validation treats null as valid, so these rules only run for the fields the client actually sent.
public record BookPatchRequest(
        @Size(max = 200, message = "Title must be at most 200 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
        String title,

        @ValidIsbn
        String isbn,

        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        @Min(value = 1, message = "Pages must be at least 1")
        @Max(value = 5000, message = "Pages must be at most 5000")
        Integer pages) {
}
