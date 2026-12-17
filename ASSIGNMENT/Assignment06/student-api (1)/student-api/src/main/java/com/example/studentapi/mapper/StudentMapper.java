package com.example.studentapi.mapper;

import com.example.studentapi.dto.StudentPatchRequest;
import com.example.studentapi.dto.StudentRequest;
import com.example.studentapi.dto.StudentResponse;
import com.example.studentapi.entity.Student;
import org.springframework.stereotype.Component;

/** Translates between DTOs and the entity so neither layer knows about the other's shape. */
@Component
public class StudentMapper {

    public Student toEntity(StudentRequest r) {
        Student s = new Student();
        replace(r, s);
        return s;
    }

    /** PUT semantics: overwrite every mutable field. */
    public void replace(StudentRequest r, Student s) {
        s.setFirstName(r.firstName().trim());
        s.setLastName(r.lastName().trim());
        s.setEmail(normalizeEmail(r.email()));
        s.setDateOfBirth(r.dateOfBirth());
        s.setCourse(r.course().trim());
        s.setGpa(r.gpa());
    }

    /** PATCH semantics: touch only the fields that were supplied. */
    public void patch(StudentPatchRequest r, Student s) {
        if (r.firstName() != null) s.setFirstName(r.firstName().trim());
        if (r.lastName() != null) s.setLastName(r.lastName().trim());
        if (r.email() != null) s.setEmail(normalizeEmail(r.email()));
        if (r.dateOfBirth() != null) s.setDateOfBirth(r.dateOfBirth());
        if (r.course() != null) s.setCourse(r.course().trim());
        if (r.gpa() != null) s.setGpa(r.gpa());
    }

    public StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getFirstName(), s.getLastName(), s.getEmail(),
                s.getDateOfBirth(), s.getCourse(), s.getGpa(), s.getCreatedAt(), s.getUpdatedAt());
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
