package com.hcl.books;

import com.hcl.books.dto.BookListItemResponse;
import com.hcl.books.dto.PageResponse;
import com.hcl.books.entity.Author;
import com.hcl.books.entity.Book;
import com.hcl.books.entity.Tag;
import com.hcl.books.repository.AuthorRepository;
import com.hcl.books.repository.BookRepository;
import com.hcl.books.repository.TagRepository;
import com.hcl.books.service.BookService;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// PROOF OF "no N+1 in the main list": Hibernate counts every SQL statement it sends to the database.
// 6 authors x 2 books = 12 books. The N+1 list needs 1 + 6 + 1 queries; the page query needs at most 3.
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@ActiveProfiles("test")
class QueryCountIntegrationTest {

    @Autowired private BookService bookService;
    @Autowired private AuthorRepository authorRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private TagRepository tagRepository;
    @Autowired private EntityManagerFactory entityManagerFactory;

    // seeds once, whichever test runs first
    private void ensureSeeded() {
        if (bookRepository.count() > 0) {
            return;
        }
        Tag java = tagRepository.save(new Tag("java"));
        for (int a = 1; a <= 6; a++) {
            Author author = authorRepository.save(new Author("Author " + a, "author" + a + "@count.test"));
            for (int b = 1; b <= 2; b++) {
                Book book = new Book("Book " + a + "-" + b, "ISBN-" + a + "-" + b, new BigDecimal("10.00").add(BigDecimal.valueOf(a)), 100, author);
                book.getTags().add(java);
                bookRepository.save(book);
            }
        }
    }

    @Test
    void pagedList_usesAFixedNumberOfQueries_whileTheNPlusOneListGrows() {
        ensureSeeded();
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();

        statistics.clear();
        List<BookListItemResponse> bad = bookService.listWithNPlusOneProblem();
        long badQueries = statistics.getPrepareStatementCount();

        statistics.clear();
        PageResponse<BookListItemResponse> good = bookService.listPage(PageRequest.of(0, 10, Sort.by("title")));
        long goodQueries = statistics.getPrepareStatementCount();

        System.out.println("N+1 list queries: " + badQueries + "   |   fixed paged list queries: " + goodQueries);

        assertThat(bad).hasSize(12);
        assertThat(good.content()).hasSize(10);
        assertThat(good.totalElements()).isEqualTo(12);
        assertThat(badQueries).isGreaterThan(6);       // 1 for the books + 1 per author (+ tags)
        assertThat(goodQueries).isLessThanOrEqualTo(3); // count + books with author + tags in one batch
        assertThat(goodQueries).isLessThan(badQueries);
    }

    @Test
    void pagedList_isSorted_andRejectsUnknownSortFields() {
        ensureSeeded();
        PageResponse<BookListItemResponse> byPriceDesc = bookService.listPage(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "price")));
        List<java.math.BigDecimal> prices = byPriceDesc.content().stream().map(BookListItemResponse::price).toList();
        assertThat(prices).hasSize(5).isSortedAccordingTo(java.util.Comparator.reverseOrder());

        org.junit.jupiter.api.Assertions.assertThrows(com.hcl.books.exception.BadRequestException.class,
                () -> bookService.listPage(PageRequest.of(0, 5, Sort.by("author.email"))));
    }
}
