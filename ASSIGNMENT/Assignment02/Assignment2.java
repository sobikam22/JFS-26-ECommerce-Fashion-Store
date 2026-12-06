import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Optional;

public class Assignment2 {

    static final List<Student> STUDENTS = List.of(
            new Student(101, "Arun",    78),
            new Student(102, "Bhavana", 45),
            new Student(103, "Charan",  92),
            new Student(104, "Divya",   50),
            new Student(105, "Eshwar",  33),
            new Student(106, "Farah",   67),
            new Student(107, "Gokul",   88),
            new Student(108, "Hema",    49),
            new Student(109, "Ishaan",  59),
            new Student(110, "Janani",  71));
    static final int PASS_MARK = 50;

    public static void main(String[] args) {
        streamStatistics();
        optionalSearch();
        textBlockReport();
    }

    static void streamStatistics() {
        System.out.println("=== Task 1: Stream statistics ===");

        long passedCount = STUDENTS.stream()
                .filter(s -> s.marks() >= PASS_MARK)
                .count();

        int highest = STUDENTS.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        double average = STUDENTS.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        System.out.println("Passed students : " + passedCount);
        System.out.println("Highest mark    : " + highest);
        System.out.printf("Average mark    : %.2f%n", average);

        IntSummaryStatistics stats = STUDENTS.stream().mapToInt(Student::marks).summaryStatistics();
        System.out.println("Summary (single pass): " + stats);
        System.out.println();
    }

    static Optional<Student> findById(int id) {
        return STUDENTS.stream()
                .filter(s -> s.id() == id)
                .findFirst();
    }

    static void optionalSearch() {
        System.out.println("=== Task 2: Optional search ===");

        findById(103).ifPresentOrElse(
                s -> System.out.println("Found: " + s),
                () -> System.out.println("Student 103 not found"));

        findById(999).ifPresentOrElse(
                s -> System.out.println("Found: " + s),
                () -> System.out.println("Student 999 not found"));

        String name = findById(999).map(Student::name).orElse("Unknown student");
        System.out.println("Name lookup for 999: " + name);
        System.out.println();
    }

    static String gradeFor(int marks) {
        return switch (marks / 10) {
            case 10, 9 -> "A";
            case 8     -> "B";
            case 7     -> "C";
            case 6     -> "D";
            case 5     -> "E";
            default    -> "F";
        };
    }

    static void textBlockReport() {
        System.out.println("=== Task 3: Text-block report ===");

        StringBuilder rows = new StringBuilder();
        for (Student s : STUDENTS) {
            rows.append(String.format("%-5d %-9s %-6d %s%n", s.id(), s.name(), s.marks(), gradeFor(s.marks())));
        }

        String report = """
                STUDENT RESULT REPORT
                ---------------------------
                ID    Name      Marks  Grade
                ---------------------------
                %s---------------------------
                Total students: %d
                """.formatted(rows, STUDENTS.size());

        System.out.print(report);
    }
}