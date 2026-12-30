package com.hcl.books.exception;

// Unchecked (RuntimeException), so @Transactional rolls back when it is thrown.
public class InvalidLoanStateException extends RuntimeException {
    public InvalidLoanStateException(String message) { super(message); }
}
