package com.example.grades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class StudentServiceTest {
    private StudentRepository repository;
    private StudentService service;

    @BeforeEach
    void setUp() {
        repository = mock(StudentRepository.class);
        service = new StudentService(repository, new GradeCalculator());
    }

    @Test
    void registerSavesStudentWithTrimmedName() {
        Student expected = new Student("S1", "Asha", 80);
        when(repository.saveIfAbsent(expected)).thenReturn(true);

        assertEquals(expected, service.register("S1", "  Asha ", 80));
        verify(repository).saveIfAbsent(expected);
    }

    @Test
    void registerRejectsDuplicateId() {
        when(repository.saveIfAbsent(new Student("S1", "Asha", 80))).thenReturn(false);

        assertThrows(DuplicateStudentException.class, () -> service.register("S1", "Asha", 80));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "a b", "../x", "123456789012345678901"})
    void registerRejectsInvalidIdWithoutSaving(String id) {
        assertThrows(IllegalArgumentException.class, () -> service.register(id, "Asha", 80));
        verify(repository, never()).saveIfAbsent(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void registerRejectsMissingNameWithoutSaving(String name) {
        assertThrows(IllegalArgumentException.class, () -> service.register("S1", name, 80));
        verify(repository, never()).saveIfAbsent(any());
    }

    @ParameterizedTest
    @CsvSource({"-1", "101"})
    void registerRejectsInvalidMarkWithoutSaving(int mark) {
        assertThrows(IllegalArgumentException.class, () -> service.register("S1", "Asha", mark));
        verify(repository, never()).saveIfAbsent(any());
    }

    @Test
    void findDelegatesToRepository() {
        Optional<Student> stored = Optional.of(new Student("S1", "Asha", 60));
        when(repository.findById("S1")).thenReturn(stored);

        assertEquals(stored, service.find("S1"));
        verify(repository).findById("S1");
    }
}
