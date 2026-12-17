package com.example.studentapi.controller;

import com.example.studentapi.dto.PageResponse;
import com.example.studentapi.dto.StudentPatchRequest;
import com.example.studentapi.dto.StudentRequest;
import com.example.studentapi.dto.StudentResponse;
import com.example.studentapi.exception.ApiError;
import com.example.studentapi.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/** HTTP adapter only: parse/validate input, delegate to the service, shape the HTTP response. */
@RestController
@RequestMapping("/api/v1/students")
@Validated
@Tag(name = "Students", description = "Manage student records")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List students (paged), optionally filtered by course")
    @ApiResponse(responseCode = "200", description = "Page of students")
    @ApiResponse(responseCode = "400", description = "Invalid paging parameters",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public PageResponse<StudentResponse> list(
            @Parameter(description = "Case-insensitive course name filter") @RequestParam(required = false) String course,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @Parameter(description = "Page size (1-100)") @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") int size) {
        return service.list(course, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student by id")
    @ApiResponse(responseCode = "200", description = "Student found")
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public StudentResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @Operation(summary = "Create a student")
    @ApiResponse(responseCode = "201", description = "Student created; Location header points to the new resource")
    @ApiResponse(responseCode = "400", description = "Validation failed",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Email already in use",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a student (all fields required)")
    @ApiResponse(responseCode = "200", description = "Student replaced")
    @ApiResponse(responseCode = "400", description = "Validation failed",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Email already in use",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public StudentResponse replace(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a student (only supplied fields change)")
    @ApiResponse(responseCode = "200", description = "Student updated")
    @ApiResponse(responseCode = "400", description = "Validation failed",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Email already in use",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public StudentResponse patch(@PathVariable Long id, @Valid @RequestBody StudentPatchRequest request) {
        return service.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a student")
    @ApiResponse(responseCode = "204", description = "Student deleted")
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
