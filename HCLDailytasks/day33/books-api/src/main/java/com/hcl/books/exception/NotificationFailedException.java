package com.hcl.books.exception;

// Unchecked (RuntimeException), so @Transactional rolls back when it is thrown.
public class NotificationFailedException extends RuntimeException {
    public NotificationFailedException(String message) { super(message); }
}
