package com.hcl.books.repository;

import com.hcl.books.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // loans that have not been returned yet (returned_at IS NULL)
    long countByMemberIdAndReturnedAtIsNull(Long memberId);

    long countByBookId(Long bookId);

    // join fetch book and member: one query, no N+1 when we build the response
    @Query("select l from Loan l join fetch l.book join fetch l.member "
            + "where l.member.id = :memberId and l.returnedAt is null order by l.borrowedAt desc")
    List<Loan> findActiveByMemberId(@Param("memberId") Long memberId);
}
