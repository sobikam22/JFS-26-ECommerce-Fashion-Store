package com.hcl.books.service;

import com.hcl.books.entity.Book;
import com.hcl.books.entity.Member;
import com.hcl.books.exception.NotificationFailedException;
import org.springframework.stereotype.Component;

// Simulates sending an e-mail receipt. Addresses ending in "@blocked.test" always fail,
// which lets us DEMONSTRATE a rollback: the receipt fails AFTER the loan was saved.
@Component
public class ReceiptSender {

    public void send(Member member, Book book) {
        if (member.getEmail().endsWith("@blocked.test")) {
            throw new NotificationFailedException("Could not send the receipt to " + member.getEmail()
                    + ", so the borrow of '" + book.getTitle() + "' was cancelled");
        }
        // a real implementation would call a mail server here
    }
}
