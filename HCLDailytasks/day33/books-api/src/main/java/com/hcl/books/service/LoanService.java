package com.hcl.books.service;

import com.hcl.books.dto.BorrowRequest;
import com.hcl.books.dto.LoanResponse;
import com.hcl.books.entity.Book;
import com.hcl.books.entity.Loan;
import com.hcl.books.entity.Member;
import com.hcl.books.exception.BorrowLimitExceededException;
import com.hcl.books.exception.InvalidLoanStateException;
import com.hcl.books.exception.ResourceNotFoundException;
import com.hcl.books.repository.BookRepository;
import com.hcl.books.repository.LoanRepository;
import com.hcl.books.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class LoanService {

    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_DAYS = 14;

    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final ReceiptSender receiptSender;

    public LoanService(LoanRepository loanRepository, MemberRepository memberRepository,
                       BookRepository bookRepository, ReceiptSender receiptSender) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.bookRepository = bookRepository;
        this.receiptSender = receiptSender;
    }

    // BORROW: several database changes that must succeed or fail TOGETHER:
    //   1. check the member's loan limit   2. take one copy from the book   3. save the loan   4. send the receipt
    // If ANY step throws a RuntimeException (no copies, limit reached, receipt fails, version conflict),
    // Spring rolls back the whole transaction: the copy count and the loan table are exactly as before.
    @Transactional
    public LoanResponse borrow(BorrowRequest request) {
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + request.memberId()));
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + request.bookId()));

        if (loanRepository.countByMemberIdAndReturnedAtIsNull(member.getId()) >= MAX_ACTIVE_LOANS) {
            throw new BorrowLimitExceededException(member.getName() + " already has " + MAX_ACTIVE_LOANS
                    + " books. Return one first.");
        }

        book.borrowCopy();     // throws BookUnavailableException at 0; the @Version check happens when the update is flushed

        LocalDate dueDate = LocalDate.now(ZoneOffset.UTC).plusDays(LOAN_DAYS);
        Loan loan = loanRepository.save(new Loan(member, book, Instant.now(), dueDate));

        receiptSender.send(member, book);     // may throw: then steps 2 and 3 are undone too
        return toResponse(loan);
    }

    @Transactional
    public LoanResponse returnLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id " + loanId));
        if (loan.getReturnedAt() != null) {
            throw new InvalidLoanStateException("Loan " + loanId + " was already returned");
        }
        loan.setReturnedAt(Instant.now());
        loan.getBook().returnCopy();
        return toResponse(loan);
    }

    // NESTED resource: GET /members/{id}/loans
    @Transactional(readOnly = true)
    public List<LoanResponse> findActiveLoans(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id " + memberId);
        }
        return loanRepository.findActiveByMemberId(memberId).stream().map(this::toResponse).toList();
    }

    private LoanResponse toResponse(Loan l) {
        return new LoanResponse(l.getId(), l.getMember().getId(), l.getMember().getName(),
                l.getBook().getId(), l.getBook().getTitle(), l.getBorrowedAt(), l.getDueDate(), l.getReturnedAt());
    }
}
