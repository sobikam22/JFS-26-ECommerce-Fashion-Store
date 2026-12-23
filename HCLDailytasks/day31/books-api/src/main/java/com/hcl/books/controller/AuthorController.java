package com.hcl.books.controller;

import com.hcl.books.dto.AuthorRequest;
import com.hcl.books.dto.AuthorResponse;
import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.service.AuthorService;
import com.hcl.books.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// @Tag groups these endpoints under one heading in Swagger UI.
// The error responses (400, 404, 409, 415, 500) are added automatically by OpenApiConfig.
@Tag(name = "Authors", description = "Authors and the books that belong to them (nested resource)")
@RestController
@RequestMapping(value = "/api/v1/authors",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class AuthorController {

    private final AuthorService authorService;
    private final BookService bookService;

    public AuthorController(AuthorService authorService, BookService bookService) {
        this.authorService = authorService;
        this.bookService = bookService;
    }

    @Operation(summary = "Create an author", description = "Body can be JSON or XML (Content-Type header).")
    @ApiResponse(responseCode = "201", description = "Author created")
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest request) {
        return authorService.create(request);
    }

    @Operation(summary = "List all authors",
            description = "Choose the response format with the Accept header: application/json (default) or application/xml.")
    @ApiResponse(responseCode = "200", description = "List of authors")
    @GetMapping
    public List<AuthorResponse> list() {
        return authorService.findAll();
    }

    @Operation(summary = "Get one author by id")
    @ApiResponse(responseCode = "200", description = "The author")
    @GetMapping("/{id}")
    public AuthorResponse get(@Parameter(description = "Author id", example = "1") @PathVariable Long id) {
        return authorService.findById(id);
    }

    @Operation(summary = "List the books of one author (nested resource)",
            description = "Returns 404 if the author does not exist.")
    @ApiResponse(responseCode = "200", description = "Books written by this author")
    @GetMapping("/{authorId}/books")
    public List<BookResponse> booksOfAuthor(@Parameter(description = "Author id", example = "1") @PathVariable Long authorId) {
        return bookService.findByAuthor(authorId);
    }

    @Operation(summary = "Add a book to an author (nested resource)",
            description = "The author comes from the URL. ISBN must be valid and not already used.")
    @ApiResponse(responseCode = "201", description = "Book created for this author")
    @PostMapping(value = "/{authorId}/books",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse addBook(@Parameter(description = "Author id", example = "1") @PathVariable Long authorId,
                                @Valid @RequestBody BookRequest request) {
        return bookService.createForAuthor(authorId, request);
    }
}
