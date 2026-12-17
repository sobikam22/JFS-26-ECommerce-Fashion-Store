package com.example.studentapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "A student record as returned by the API")
public record StudentResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Asha") String firstName,
        @Schema(example = "Kumar") String lastName,
        @Schema(example = "asha.kumar@example.com") String email,
        @Schema(example = "2004-05-17", type = "string", format = "date") LocalDate dateOfBirth,
        @Schema(example = "Computer Science") String course,
        @Schema(example = "3.75") BigDecimal gpa,
        Instant createdAt,
        Instant updatedAt
) {}
