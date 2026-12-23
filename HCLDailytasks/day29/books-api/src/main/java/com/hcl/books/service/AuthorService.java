package com.hcl.books.service;

import com.hcl.books.dto.AuthorRequest;
import com.hcl.books.dto.AuthorResponse;
import com.hcl.books.entity.Author;
import com.hcl.books.exception.ResourceNotFoundException;
import com.hcl.books.repository.AuthorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        return toResponse(authorRepository.save(new Author(request.name(), request.email())));
    }

    @Transactional(readOnly = true)
    public List<AuthorResponse> findAll() {
        return authorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AuthorResponse findById(Long id) {
        return toResponse(getAuthor(id));
    }

    // Shared with BookService so the "author not found" rule lives in one place
    Author getAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id " + id));
    }

    private AuthorResponse toResponse(Author a) {
        return new AuthorResponse(a.getId(), a.getName(), a.getEmail());
    }
}
