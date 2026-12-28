package com.example.grades;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryStudentRepository implements StudentRepository {
    private final Map<String, Student> students = new ConcurrentHashMap<>();

    @Override
    public Optional<Student> findById(String id) {
        return Optional.ofNullable(students.get(id));
    }

    @Override
    public boolean saveIfAbsent(Student student) {
        return students.putIfAbsent(student.id(), student) == null;
    }
}
