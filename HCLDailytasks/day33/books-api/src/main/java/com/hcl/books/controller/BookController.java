package com.hcl.books.controller;

import com.hcl.books.dto.AuthorBookCountResponse;
import com.hcl.books.dto.BookListItemResponse;
import com.hcl.books.dto.BookPatchRequest;
import com.hcl.books.dto.PageResponse;
import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/books",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // Same URL, two formats:  Accept: application/json  ->  JSON     Accept: application/xml  ->  XML
    @GetMapping
    public List<BookResponse> list() {
        return bookService.findAll();
    }

    // The paths below are fixed words, so Spring picks them before the "/{id}" pattern.

    // GET /api/v1/books/search?title=java   or   /search?author=bloch
    @GetMapping("/search")
    public List<BookResponse> search(@RequestParam(required = false) String title,
                                     @RequestParam(required = false) String author) {
        return bookService.search(title, author);
    }

    // GET /api/v1/books/price-range?min=500&max=1000
    @GetMapping("/price-range")
    public List<BookResponse> priceRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max) {
        return bookService.findByPriceRange(min, max);
    }

    // GET /api/v1/books/affordable?authorId=1&maxPrice=1000
    @GetMapping("/affordable")
    public List<BookResponse> affordable(@RequestParam Long authorId, @RequestParam BigDecimal maxPrice) {
        return bookService.findAffordableByAuthor(authorId, maxPrice);
    }

    // GET /api/v1/books/stats/by-author
    @GetMapping("/stats/by-author")
    public List<AuthorBookCountResponse> statsByAuthor() {
        return bookService.countBooksPerAuthor();
    }

    // GET /api/v1/books/page?page=0&size=10&sort=price,desc     (default size 20, max 100, set in application.properties)
    @GetMapping("/page")
    public PageResponse<BookListItemResponse> page(Pageable pageable) {
        return bookService.listPage(pageable);
    }

    // DEMO ONLY: the same list WITH the N+1 problem. Watch the SQL in the console, then compare with /page.
    @GetMapping("/demo/n-plus-one")
    public List<BookListItemResponse> nPlusOneDemo() {
        return bookService.listWithNPlusOneProblem();
    }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable Long id) {
        return bookService.findById(id);
    }

    // PUT = full replacement (all fields required in the body)
    @PutMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public BookResponse replace(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.replace(id, request);
    }

    // PATCH = partial update (send only the fields that change)
    @PatchMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public BookResponse patch(@PathVariable Long id, @Valid @RequestBody BookPatchRequest request) {
        return bookService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookService.delete(id);
    }
}
