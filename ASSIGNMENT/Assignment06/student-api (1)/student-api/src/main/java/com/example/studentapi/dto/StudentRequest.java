package com.example.studentapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Full representation used by POST (create) and PUT (replace). */
@Schema(description = "Payload to create or fully replace a student")
public record StudentRequest(

        @Schema(example = "Asha")
        @NotBlank(message = "firstName is required")
        @Size(max = 50, message = "firstName must be at most 50 characters")
        String firstName,

        @Schema(example = "Kumar")
        @NotBlank(message = "lastName is required")
        @Size(max = 50, message = "lastName must be at most 50 characters")
        String lastName,

        @Schema(example = "asha.kumar@example.com")
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid address")
        @Size(max = 120, message = "email must be at most 120 characters")
        String email,

        @Schema(example = "2004-05-17", type = "string", format = "date")
        @NotNull(message = "dateOfBirth is required")
        @Past(message = "dateOfBirth must be in the past")
        LocalDate dateOfBirth,

        @Schema(example = "Computer Science")
        @NotBlank(message = "course is required")
        @Size(max = 80, message = "course must be at most 80 characters")
        String course,

        @Schema(description = "Optional, 0.00 - 4.00", example = "3.75")
        @DecimalMin(value = "0.0", message = "gpa must be >= 0.0")
        @DecimalMax(value = "4.0", message = "gpa must be <= 4.0")
        @Digits(integer = 1, fraction = 2, message = "gpa must have at most 2 decimal places")
        BigDecimal gpa
) {}
