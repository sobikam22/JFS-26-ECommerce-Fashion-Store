package com.example.grades;

public class DuplicateStudentException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DuplicateStudentException(String id) {
        super("Student already exists: " + id);
    }
}
