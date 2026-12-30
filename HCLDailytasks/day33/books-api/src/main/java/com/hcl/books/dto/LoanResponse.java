package com.hcl.books.dto;

import java.time.Instant;
import java.time.LocalDate;

public record LoanResponse(Long id, Long memberId, String memberName, Long bookId, String bookTitle,
                           Instant borrowedAt, LocalDate dueDate, Instant returnedAt) {
}
