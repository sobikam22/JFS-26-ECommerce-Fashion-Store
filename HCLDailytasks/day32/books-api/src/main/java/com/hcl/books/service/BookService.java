package com.hcl.books.service;

import com.hcl.books.dto.AuthorBookCountResponse;
import com.hcl.books.dto.BookPatchRequest;
import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.entity.Author;
import com.hcl.books.entity.Book;
import com.hcl.books.exception.BadRequestException;
import com.hcl.books.exception.DuplicateResourceException;
import com.hcl.books.exception.ResourceNotFoundException;
import com.hcl.books.repository.AuthorBookCount;
import com.hcl.books.repository.AuthorRepository;
import com.hcl.books.repository.BookRepository;
import com.hcl.books.validation.IsbnValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional
    public BookResponse createForAuthor(Long authorId, BookRequest request) {
        Author author = findAuthor(authorId);
        String isbn = IsbnValidator.normalize(request.isbn());          // store "9780134685991", not "978-0-13-..."
        if (bookRepository.existsByIsbn(isbn)) {
            throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists");
        }
        Book book = new Book(request.title(), isbn, request.price(), request.pages(), author);
        return toResponse(bookRepository.save(book));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findByAuthor(Long authorId) {
        findAuthor(authorId);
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

    @Transactional
    public BookResponse replace(Long id, BookRequest request) {
        Book book = findBook(id);
        String isbn = IsbnValidator.normalize(request.isbn());
        if (bookRepository.existsByIsbnAndIdNot(isbn, id)) {
            throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists");
        }
        book.setTitle(request.title());
        book.setIsbn(isbn);
        book.setPrice(request.price());
        book.setPages(request.pages());
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public BookResponse patch(Long id, BookPatchRequest request) {
        // an empty PATCH body {} changes nothing, so tell the client instead of silently doing nothing
        if (request.title() == null && request.isbn() == null && request.price() == null && request.pages() == null) {
            throw new BadRequestException("Send at least one field to update");
        }
        Book book = findBook(id);
        if (request.title() != null) {
            book.setTitle(request.title());
        }
        if (request.isbn() != null) {
            String isbn = IsbnValidator.normalize(request.isbn());
            if (bookRepository.existsByIsbnAndIdNot(isbn, id)) {
                throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists");
            }
            book.setIsbn(isbn);
        }
        if (request.price() != null) {
            book.setPrice(request.price());
        }
        if (request.pages() != null) {
            book.setPages(request.pages());
        }
        return toResponse(bookRepository.save(book));
    }

    // GET /books/search?title=java   or   ?author=bloch   (title wins if both are sent)
    @Transactional(readOnly = true)
    public List<BookResponse> search(String title, String author) {
        List<Book> found;
        if (title != null && !title.isBlank()) {
            found = bookRepository.findByTitleContainingIgnoreCase(title.trim());
        } else if (author != null && !author.isBlank()) {
            found = bookRepository.findByAuthorNameContainingIgnoreCase(author.trim());
        } else {
            found = bookRepository.findAll();
        }
        return found.stream().map(this::toResponse).toList();
    }

    // GET /books/price-range?min=500&max=1000
    @Transactional(readOnly = true)
    public List<BookResponse> findByPriceRange(BigDecimal min, BigDecimal max) {
        if (min.compareTo(max) > 0) {
            throw new BadRequestException("min must not be greater than max");
        }
        return bookRepository.findByPriceBetween(min, max).stream().map(this::toResponse).toList();
    }

    // GET /books/affordable?authorId=1&maxPrice=1000
    @Transactional(readOnly = true)
    public List<BookResponse> findAffordableByAuthor(Long authorId, BigDecimal maxPrice) {
        findAuthor(authorId);
        return bookRepository.findAffordableByAuthor(authorId, maxPrice).stream().map(this::toResponse).toList();
    }

    // GET /books/stats/by-author   (native SQL with a LEFT JOIN and GROUP BY)
    @Transactional(readOnly = true)
    public List<AuthorBookCountResponse> countBooksPerAuthor() {
        return bookRepository.countBooksPerAuthor().stream()
                .map(row -> new AuthorBookCountResponse(row.getAuthorName(), row.getBookCount()))
                .toList();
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
