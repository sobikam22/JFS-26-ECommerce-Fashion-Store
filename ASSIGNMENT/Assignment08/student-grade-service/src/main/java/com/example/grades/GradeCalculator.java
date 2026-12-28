package com.example.grades;

/** Converts a mark (0-100) into a grade: 0-49 FAIL, 50-74 PASS, 75-100 DISTINCTION. */
public class GradeCalculator {
    public static final int MIN_MARK = 0;
    public static final int PASS_MARK = 50;
    public static final int DISTINCTION_MARK = 75;
    public static final int MAX_MARK = 100;

    public Grade calculate(int mark) {
        if (mark < MIN_MARK || mark > MAX_MARK) {
            throw new IllegalArgumentException("Mark must be between 0 and 100: " + mark);
        }
        if (mark >= DISTINCTION_MARK) {
            return Grade.DISTINCTION;
        }
        return mark >= PASS_MARK ? Grade.PASS : Grade.FAIL;
    }
}
