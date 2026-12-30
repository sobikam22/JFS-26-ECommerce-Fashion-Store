package com.hcl.books.exception;

// Unchecked (RuntimeException), so @Transactional rolls back when it is thrown.
public class BookUnavailableException extends RuntimeException {
    public BookUnavailableException(String message) { super(message); }
}
