package com.hcl.books.repository;

import com.hcl.books.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    // SELECT * FROM book WHERE author_id = ?   (used by the nested URL /authors/{id}/books)
    List<Book> findByAuthorId(Long authorId);
}
