package com.hcl.books.exception;

// Unchecked (RuntimeException), so @Transactional rolls back when it is thrown.
public class BorrowLimitExceededException extends RuntimeException {
    public BorrowLimitExceededException(String message) { super(message); }
}
