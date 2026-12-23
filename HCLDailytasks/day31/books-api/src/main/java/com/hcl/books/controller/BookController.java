package com.hcl.books.controller;

import com.hcl.books.dto.BookPatchRequest;
import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Books", description = "Read, replace (PUT), partially update (PATCH) and delete books")
@RestController
@RequestMapping(value = "/api/v1/books",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "List all books",
            description = "Choose the response format with the Accept header: application/json (default) or application/xml.")
    @ApiResponse(responseCode = "200", description = "List of books")
    @GetMapping
    public List<BookResponse> list() {
        return bookService.findAll();
    }

    @Operation(summary = "Get one book by id")
    @ApiResponse(responseCode = "200", description = "The book")
    @GetMapping("/{id}")
    public BookResponse get(@Parameter(description = "Book id", example = "1") @PathVariable Long id) {
        return bookService.findById(id);
    }

    @Operation(summary = "Replace a book (PUT)",
            description = "Full replacement: every field in the body is required and overwrites the stored value.")
    @ApiResponse(responseCode = "200", description = "The updated book")
    @PutMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public BookResponse replace(@Parameter(description = "Book id", example = "1") @PathVariable Long id,
                                @Valid @RequestBody BookRequest request) {
        return bookService.replace(id, request);
    }

    @Operation(summary = "Partially update a book (PATCH)",
            description = "Send only the fields to change. Fields that are missing stay unchanged. "
                    + "An empty body returns 400.")
    @ApiResponse(responseCode = "200", description = "The updated book")
    @PatchMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public BookResponse patch(@Parameter(description = "Book id", example = "1") @PathVariable Long id,
                              @Valid @RequestBody BookPatchRequest request) {
        return bookService.patch(id, request);
    }

    @Operation(summary = "Delete a book")
    @ApiResponse(responseCode = "204", description = "Deleted (no body)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "Book id", example = "1") @PathVariable Long id) {
        bookService.delete(id);
    }
}
