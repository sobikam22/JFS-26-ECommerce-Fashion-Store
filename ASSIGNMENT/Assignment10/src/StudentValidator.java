public class StudentValidator {
    public void validate(Student s) {
        if (s.name() == null || s.name().isBlank() || s.email() == null
                || !s.email().contains("@") || s.fee() < 0) {
            throw new IllegalArgumentException("Invalid student details");
        }
    }
}
