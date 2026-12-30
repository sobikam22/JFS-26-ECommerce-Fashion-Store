package com.hcl.books.repository;

import com.hcl.books.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // ---------- derived queries: Spring writes the SQL from the method name ----------

    // SELECT * FROM book WHERE author_id = ?
    List<Book> findByAuthorId(Long authorId);

    // WHERE LOWER(title) LIKE LOWER('%text%')
    List<Book> findByTitleContainingIgnoreCase(String title);

    // Follows the relationship book.author.name (join to author):  WHERE LOWER(author.name) LIKE LOWER('%text%')
    List<Book> findByAuthorNameContainingIgnoreCase(String authorName);

    // WHERE price BETWEEN ? AND ?
    List<Book> findByPriceBetween(BigDecimal min, BigDecimal max);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    // ---------- @Query with JPQL (works on entities and fields, not tables and columns) ----------
    @Query("select b from Book b where b.author.id = :authorId and b.price <= :maxPrice order by b.price asc")
    List<Book> findAffordableByAuthor(@Param("authorId") Long authorId, @Param("maxPrice") BigDecimal maxPrice);

    // ---------- @Query with native SQL (real table and column names) ----------
    @Query(value = """
            select a.name as authorName, count(b.id) as bookCount
            from author a
            left join book b on b.author_id = a.id
            group by a.id, a.name
            order by bookCount desc, a.name
            """, nativeQuery = true)
    List<AuthorBookCount> countBooksPerAuthor();

    // ---------- N+1 FIX ----------
    // "join fetch b.author" loads each book AND its author in ONE query.
    // Pagination + sorting come from the Pageable (Spring adds ORDER BY, LIMIT and OFFSET).
    // countQuery is separate because a count must not contain the fetch join.
    // Note: join-fetching a COLLECTION (tags) together with paging makes Hibernate page in memory,
    // so tags are loaded with @BatchSize on Book.tags instead.
    @Query(value = "select b from Book b join fetch b.author",
            countQuery = "select count(b) from Book b")
    Page<Book> findAllWithAuthor(Pageable pageable);
}
