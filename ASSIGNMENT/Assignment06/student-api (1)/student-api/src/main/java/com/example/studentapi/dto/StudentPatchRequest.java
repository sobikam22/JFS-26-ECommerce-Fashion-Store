package com.example.studentapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Partial update: every field is optional; only supplied (non-null) fields are validated and applied. */
@Schema(description = "Partial update. Omit any field you do not want to change")
public record StudentPatchRequest(

        @Schema(example = "Asha")
        @Pattern(regexp = ".*\\S.*", message = "firstName must not be blank")
        @Size(max = 50, message = "firstName must be at most 50 characters")
        String firstName,

        @Schema(example = "Kumar")
        @Pattern(regexp = ".*\\S.*", message = "lastName must not be blank")
        @Size(max = 50, message = "lastName must be at most 50 characters")
        String lastName,

        @Schema(example = "asha.new@example.com")
        @Email(message = "email must be a valid address")
        @Size(max = 120, message = "email must be at most 120 characters")
        String email,

        @Schema(example = "2004-05-17", type = "string", format = "date")
        @Past(message = "dateOfBirth must be in the past")
        LocalDate dateOfBirth,

        @Schema(example = "Data Science")
        @Pattern(regexp = ".*\\S.*", message = "course must not be blank")
        @Size(max = 80, message = "course must be at most 80 characters")
        String course,

        @Schema(example = "3.90")
        @DecimalMin(value = "0.0", message = "gpa must be >= 0.0")
        @DecimalMax(value = "4.0", message = "gpa must be <= 4.0")
        @Digits(integer = 1, fraction = 2, message = "gpa must have at most 2 decimal places")
        BigDecimal gpa
) {}
