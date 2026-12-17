package com.example.studentapi.service;

import com.example.studentapi.dto.PageResponse;
import com.example.studentapi.dto.StudentPatchRequest;
import com.example.studentapi.dto.StudentRequest;
import com.example.studentapi.dto.StudentResponse;
import com.example.studentapi.entity.Student;
import com.example.studentapi.exception.DuplicateEmailException;
import com.example.studentapi.exception.StudentNotFoundException;
import com.example.studentapi.mapper.StudentMapper;
import com.example.studentapi.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business rules and transaction boundaries. Knows nothing about HTTP. */
@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository repository;
    private final StudentMapper mapper;

    public StudentService(StudentRepository repository, StudentMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public PageResponse<StudentResponse> list(String course, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        Page<Student> result = (course == null || course.isBlank())
                ? repository.findAll(pageable)
                : repository.findByCourseIgnoreCase(course.trim(), pageable);
        return PageResponse.from(result.map(mapper::toResponse));
    }

    public StudentResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        String email = StudentMapper.normalizeEmail(request.email());
        if (repository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Transactional
    public StudentResponse replace(Long id, StudentRequest request) {
        Student student = find(id);
        String email = StudentMapper.normalizeEmail(request.email());
        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateEmailException(email);
        }
        mapper.replace(request, student);
        return mapper.toResponse(repository.save(student));
    }

    @Transactional
    public StudentResponse patch(Long id, StudentPatchRequest request) {
        Student student = find(id);
        if (request.email() != null) {
            String email = StudentMapper.normalizeEmail(request.email());
            if (repository.existsByEmailAndIdNot(email, id)) {
                throw new DuplicateEmailException(email);
            }
        }
        mapper.patch(request, student);
        return mapper.toResponse(repository.save(student));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Student find(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }
}
