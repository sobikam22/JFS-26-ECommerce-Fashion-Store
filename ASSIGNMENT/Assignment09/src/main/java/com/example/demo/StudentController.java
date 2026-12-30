package com.example.demo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentController {
    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    public record Registration(@NotBlank String name,
                               @NotBlank @Email String email,
                               @NotBlank @Size(min = 8) String password) {}

    @PostMapping("/api/students")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody Registration registration) {
        // Demo switch to trigger a service failure
        if ("fail".equalsIgnoreCase(registration.name())) {
            throw new IllegalStateException("Simulated database outage");
        }
        log.info("Student registration succeeded");
    }
}
