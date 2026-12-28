package com.example.grades;

import java.util.Optional;
import java.util.regex.Pattern;

public class StudentService {
    private static final Pattern VALID_ID = Pattern.compile("[A-Za-z0-9-]{1,20}");

    private final StudentRepository repository;
    private final GradeCalculator calculator;

    public StudentService(StudentRepository repository, GradeCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    public Student register(String id, String name, int mark) {
        if (id == null || !VALID_ID.matcher(id).matches()) {
            throw new IllegalArgumentException("Id must be 1-20 letters, digits or hyphens");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        calculator.calculate(mark); // rejects out-of-range marks before saving
        Student student = new Student(id, name.strip(), mark);
        if (!repository.saveIfAbsent(student)) {
            throw new DuplicateStudentException(id);
        }
        return student;
    }

    public Optional<Student> find(String id) {
        return repository.findById(id);
    }

    public Grade gradeOf(Student student) {
        return calculator.calculate(student.mark());
    }
}
