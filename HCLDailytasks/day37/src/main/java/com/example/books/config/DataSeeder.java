package com.example.books.config;

import com.example.books.book.Book;
import com.example.books.book.BookRepository;
import com.example.books.user.AppUser;
import com.example.books.user.AppUserRepository;
import com.example.books.user.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Demo data for local use. Change these passwords for anything real. */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(AppUserRepository users, BookRepository books, PasswordEncoder encoder) {
        return args -> {
            users.save(new AppUser("admin", encoder.encode("admin123"), Role.ADMIN));
            users.save(new AppUser("user", encoder.encode("user123"), Role.USER));
            books.save(new Book("Clean Code", "Robert C. Martin"));
            books.save(new Book("Effective Java", "Joshua Bloch"));
        };
    }
}
