package com.example.books.book;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Reading: USER or ADMIN (URL rule). Writing: ADMIN only (@PreAuthorize). */
@RestController
@RequestMapping("/api/books")
public class BookController {

    public record BookRequest(@NotBlank String title, @NotBlank String author) {
    }

    private final BookRepository books;

    public BookController(BookRepository books) {
        this.books = books;
    }

    @GetMapping
    public List<Book> all() {
        return books.findAll();
    }

    @GetMapping("/{id}")
    public Book one(@PathVariable Long id) {
        return find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Book create(@Valid @RequestBody BookRequest request) {
        return books.save(new Book(request.title(), request.author()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Book update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        Book book = find(id);
        book.update(request.title(), request.author());
        return books.save(book);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        books.delete(find(id));
    }

    private Book find(Long id) {
        return books.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }
}
