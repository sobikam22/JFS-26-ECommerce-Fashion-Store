package com.hcl.books.controller;

import com.hcl.books.dto.AuthorRequest;
import com.hcl.books.dto.AuthorResponse;
import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.service.AuthorService;
import com.hcl.books.service.BookService;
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

// API VERSIONING (option 1: in the URL): /api/v1/...
// produces = the formats this controller can SEND; the client picks one with the Accept header.
// First in the list (JSON) is the default when the client sends no Accept header or */*.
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

    // consumes = the formats this endpoint can READ; the client states its body format with Content-Type.
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest request) {
        return authorService.create(request);
    }

    @GetMapping
    public List<AuthorResponse> list() {
        return authorService.findAll();
    }

    @GetMapping("/{id}")
    public AuthorResponse get(@PathVariable Long id) {
        return authorService.findById(id);
    }

    // ---------- NESTED RESOURCE: books that belong to one author ----------

    // GET /api/v1/authors/1/books
    @GetMapping("/{authorId}/books")
    public List<BookResponse> booksOfAuthor(@PathVariable Long authorId) {
        return bookService.findByAuthor(authorId);
    }

    // POST /api/v1/authors/1/books   (creates a book that belongs to author 1)
    @PostMapping(value = "/{authorId}/books",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse addBook(@PathVariable Long authorId, @Valid @RequestBody BookRequest request) {
        return bookService.createForAuthor(authorId, request);
    }
}
