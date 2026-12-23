package com.hcl.books.service;

import com.hcl.books.dto.BookPatchRequest;
import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.entity.Author;
import com.hcl.books.entity.Book;
import com.hcl.books.exception.ResourceNotFoundException;
import com.hcl.books.repository.AuthorRepository;
import com.hcl.books.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    // NESTED: POST /authors/{authorId}/books  - the author comes from the URL, not from the body
    @Transactional
    public BookResponse createForAuthor(Long authorId, BookRequest request) {
        Author author = findAuthor(authorId);
        Book book = new Book(request.title(), request.isbn(), request.price(), request.pages(), author);
        return toResponse(bookRepository.save(book));
    }

    // NESTED: GET /authors/{authorId}/books
    @Transactional(readOnly = true)
    public List<BookResponse> findByAuthor(Long authorId) {
        findAuthor(authorId);                                   // 404 if the author does not exist
        return bookRepository.findByAuthorId(authorId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findAll() {
        return bookRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        return toResponse(findBook(id));
    }

    // PUT = replace the WHOLE book. Every field is overwritten.
    @Transactional
    public BookResponse replace(Long id, BookRequest request) {
        Book book = findBook(id);
        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setPrice(request.price());
        book.setPages(request.pages());
        return toResponse(bookRepository.save(book));
    }

    // PATCH = change ONLY the fields the client sent. A field that is null is left untouched.
    @Transactional
    public BookResponse patch(Long id, BookPatchRequest request) {
        Book book = findBook(id);
        if (request.title() != null) book.setTitle(request.title());
        if (request.isbn() != null)  book.setIsbn(request.isbn());
        if (request.price() != null) book.setPrice(request.price());
        if (request.pages() != null) book.setPages(request.pages());
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        bookRepository.delete(findBook(id));
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));
    }

    private Author findAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id " + id));
    }

    private BookResponse toResponse(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getIsbn(), b.getPrice(), b.getPages(), b.getAuthor().getId());
    }
}
