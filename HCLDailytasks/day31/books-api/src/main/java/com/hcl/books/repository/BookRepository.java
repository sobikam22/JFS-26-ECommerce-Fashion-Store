package com.hcl.books.repository;

import com.hcl.books.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByAuthorId(Long authorId);

    // SELECT COUNT(*) > 0 FROM book WHERE isbn = ?
    boolean existsByIsbn(String isbn);

    // same, but ignoring the book we are updating
    boolean existsByIsbnAndIdNot(String isbn, Long id);
}
