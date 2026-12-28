package com.example.grades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GradeCalculatorTest {
    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest(name = "mark {0} -> {1}")
    @CsvSource({"0,FAIL", "49,FAIL", "50,PASS", "74,PASS", "75,DISTINCTION", "100,DISTINCTION"})
    void gradesBoundaryMarks(int mark, Grade expected) {
        assertEquals(expected, calculator.calculate(mark));
    }

    @ParameterizedTest(name = "mark {0} is rejected")
    @ValueSource(ints = {Integer.MIN_VALUE, -1, 101, Integer.MAX_VALUE})
    void rejectsOutOfRangeMarks(int mark) {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(mark));
    }
}
