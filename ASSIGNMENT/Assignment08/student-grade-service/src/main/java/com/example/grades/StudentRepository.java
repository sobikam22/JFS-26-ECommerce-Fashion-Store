package com.example.grades;

import java.util.Optional;

public interface StudentRepository {
    Optional<Student> findById(String id);

    /** Stores the student only if the id is unused. Returns false if it already exists. */
    boolean saveIfAbsent(Student student);
}
