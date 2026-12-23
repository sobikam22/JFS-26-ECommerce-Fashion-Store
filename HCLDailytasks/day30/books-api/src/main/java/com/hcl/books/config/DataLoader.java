package com.hcl.books.config;

import com.hcl.books.entity.Author;
import com.hcl.books.entity.Book;
import com.hcl.books.repository.AuthorRepository;
import com.hcl.books.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// Runs once at startup: puts a few rows in the in-memory database so you can test immediately.
@Component
public class DataLoader implements CommandLineRunner {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public DataLoader(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public void run(String... args) {
        if (authorRepository.count() > 0) {
            return;
        }
        Author bloch = authorRepository.save(new Author("Joshua Bloch", "joshua@example.com"));
        Author martin = authorRepository.save(new Author("Robert C. Martin", "robert@example.com"));

        bookRepository.save(new Book("Effective Java", "9780134685991", new BigDecimal("899.00"), 416, bloch));
        bookRepository.save(new Book("Java Concurrency in Practice", "9780321349606", new BigDecimal("1099.00"), 384, bloch));
        bookRepository.save(new Book("Clean Code", "9780132350884", new BigDecimal("999.00"), 464, martin));
    }
}
