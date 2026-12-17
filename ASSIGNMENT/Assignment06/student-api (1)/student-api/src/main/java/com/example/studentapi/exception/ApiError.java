package com.example.studentapi.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/** Uniform error body returned for every failure. */
@Schema(description = "Standard error response")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(
        @Schema(example = "2026-12-17T10:15:30Z") Instant timestamp,
        @Schema(example = "400") int status,
        @Schema(example = "Bad Request") String error,
        @Schema(example = "Validation failed") String message,
        @Schema(example = "/api/v1/students") String path,
        List<FieldViolation> fieldErrors
) {
    @Schema(description = "A single invalid field")
    public record FieldViolation(
            @Schema(example = "email") String field,
            @Schema(example = "email must be a valid address") String message,
            @Schema(example = "not-an-email") Object rejectedValue
    ) {}
}
