package com.hcl.books;

import com.hcl.books.entity.Author;
import com.hcl.books.entity.Book;
import com.hcl.books.entity.Member;
import com.hcl.books.repository.AuthorRepository;
import com.hcl.books.repository.BookRepository;
import com.hcl.books.repository.LoanRepository;
import com.hcl.books.repository.MemberRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Proves the Day 33 requirements on a real (H2) database, with nothing mocked:
//   * the transactional "borrow" rolls back when a later step fails
//   * business rules return 409
//   * @Version detects a conflicting update
//   * two simultaneous borrows of the LAST copy: exactly one wins
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BorrowAndConcurrencyIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private BookRepository bookRepository;
    @Autowired private AuthorRepository authorRepository;
    @Autowired private MemberRepository memberRepository;
    @Autowired private LoanRepository loanRepository;

    // ---------- helpers: every test creates its own data with unique values ----------
    private Book newBook(int copies) {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        Author author = authorRepository.save(new Author("Author " + unique, unique + "@author.test"));
        Book book = new Book("Book " + unique, unique, new BigDecimal("100.00"), 100, author);
        book.setAvailableCopies(copies);
        return bookRepository.save(book);
    }

    private Member newMember(String domain) {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return memberRepository.save(new Member("Member " + unique, unique + "@" + domain));
    }

    private String borrowJson(Long memberId, Long bookId) {
        return "{\"memberId\":" + memberId + ",\"bookId\":" + bookId + "}";
    }

    private int copiesOf(Book book) {
        return bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies();
    }

    // ---------- tests ----------

    @Test
    void borrow_takesOneCopy_andCreatesTheLoan() throws Exception {
        Book book = newBook(3);
        Member member = newMember("library.test");

        mockMvc.perform(post("/api/v1/loans").contentType(MediaType.APPLICATION_JSON).content(borrowJson(member.getId(), book.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookTitle").value(book.getTitle()))
                .andExpect(jsonPath("$.returnedAt").doesNotExist());

        assertThat(copiesOf(book)).isEqualTo(2);
        assertThat(loanRepository.countByBookId(book.getId())).isEqualTo(1);
    }

    // THE ROLLBACK DEMO: the copy was taken and the loan was saved, THEN the receipt failed.
    // The whole transaction must be undone: copies unchanged, no loan row.
    @Test
    void borrow_whenTheReceiptFails_rollsBackEverything() throws Exception {
        Book book = newBook(3);
        Member blocked = newMember("blocked.test");

        mockMvc.perform(post("/api/v1/loans").contentType(MediaType.APPLICATION_JSON).content(borrowJson(blocked.getId(), book.getId())))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Borrow cancelled"));

        assertThat(copiesOf(book)).isEqualTo(3);                                   // copy given back by the rollback
        assertThat(loanRepository.countByBookId(book.getId())).isZero();           // loan row removed by the rollback
    }

    @Test
    void borrow_whenNoCopiesLeft_returns409() throws Exception {
        Book book = newBook(0);
        Member member = newMember("library.test");

        mockMvc.perform(post("/api/v1/loans").contentType(MediaType.APPLICATION_JSON).content(borrowJson(member.getId(), book.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Loan rule violated"));
    }

    @Test
    void borrow_whenTheMemberHasThreeBooks_returns409() throws Exception {
        Member member = newMember("library.test");
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/v1/loans").contentType(MediaType.APPLICATION_JSON)
                            .content(borrowJson(member.getId(), newBook(3).getId())))
                    .andExpect(status().isCreated());
        }
        Book fourth = newBook(3);

        mockMvc.perform(post("/api/v1/loans").contentType(MediaType.APPLICATION_JSON).content(borrowJson(member.getId(), fourth.getId())))
                .andExpect(status().isConflict());

        assertThat(copiesOf(fourth)).isEqualTo(3);
    }

    @Test
    void returnLoan_givesTheCopyBack_andASecondReturnIsRejected() throws Exception {
        Book book = newBook(1);
        Member member = newMember("library.test");
        String body = mockMvc.perform(post("/api/v1/loans").contentType(MediaType.APPLICATION_JSON).content(borrowJson(member.getId(), book.getId())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long loanId = ((Number) JsonPath.read(body, "$.id")).longValue();
        assertThat(copiesOf(book)).isZero();

        mockMvc.perform(post("/api/v1/loans/" + loanId + "/return")).andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedAt").exists());
        assertThat(copiesOf(book)).isEqualTo(1);

        mockMvc.perform(post("/api/v1/loans/" + loanId + "/return")).andExpect(status().isConflict());
    }

    // @VERSION DEMO (deterministic, no threads): two people load the same book (both see version 0).
    // The first saves (version becomes 1). The second saves a STALE copy and is rejected.
    @Test
    void version_rejectsAStaleUpdate() {
        Book book = newBook(5);
        Book firstReader = bookRepository.findById(book.getId()).orElseThrow();
        Book secondReader = bookRepository.findById(book.getId()).orElseThrow();
        assertThat(firstReader.getVersion()).isEqualTo(secondReader.getVersion());

        firstReader.setAvailableCopies(4);
        bookRepository.save(firstReader);                       // OK: UPDATE ... WHERE id=? AND version=0

        secondReader.setAvailableCopies(4);
        assertThatThrownBy(() -> bookRepository.save(secondReader))   // UPDATE ... WHERE version=0 matches 0 rows
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        assertThat(copiesOf(book)).isEqualTo(4);
    }

    // CONCURRENCY DEMO (NFR-05): two members borrow the LAST copy at the same moment.
    // Whatever the timing, exactly one gets 201 and the other gets 409, and the copy count never goes negative.
    @Test
    void twoMembersBorrowingTheLastCopy_exactlyOneSucceeds() throws Exception {
        Book book = newBook(1);
        Member first = newMember("library.test");
        Member second = newMember("library.test");

        CyclicBarrier startTogether = new CyclicBarrier(2);
        Callable<Integer> borrowAsFirst = () -> borrowAfterBarrier(startTogether, first, book);
        Callable<Integer> borrowAsSecond = () -> borrowAfterBarrier(startTogether, second, book);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> results = pool.invokeAll(List.of(borrowAsFirst, borrowAsSecond));
            List<Integer> statuses = List.of(results.get(0).get(), results.get(1).get());
            assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        } finally {
            pool.shutdownNow();
        }

        assertThat(copiesOf(book)).isZero();
        assertThat(loanRepository.countByBookId(book.getId())).isEqualTo(1);
    }

    private int borrowAfterBarrier(CyclicBarrier barrier, Member member, Book book) throws Exception {
        barrier.await();
        return mockMvc.perform(post("/api/v1/loans").contentType(MediaType.APPLICATION_JSON)
                        .content(borrowJson(member.getId(), book.getId())))
                .andReturn().getResponse().getStatus();
    }
}
