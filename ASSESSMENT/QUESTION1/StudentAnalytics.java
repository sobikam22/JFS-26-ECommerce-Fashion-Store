import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public class StudentAnalytics {

    static final class Student {
        private final int id;
        private final String name;
        private final String department;
        private final int semester;
        private final int mark1, mark2, mark3;

        Student(int id, String name, String department, int semester,
                int mark1, int mark2, int mark3) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.semester = semester;
            this.mark1 = mark1;
            this.mark2 = mark2;
            this.mark3 = mark3;
        }

        int getId()            { return id; }
        String getName()       { return name; }
        String getDepartment() { return department; }
        int getSemester()      { return semester; }
        int getTotal()         { return mark1 + mark2 + mark3; }
        double getPercentage() { return getTotal() / 3.0; }   // each subject out of 100

        @Override
        public String toString() {
            return String.format("%-4d %-10s %-6s Sem-%d  [%3d, %3d, %3d]  Total=%3d  %.2f%%",
                    id, name, department, semester, mark1, mark2, mark3,
                    getTotal(), getPercentage());
        }
    }

    private static final List<Student> STUDENTS = List.of(
            new Student(101, "Arun",    "CSE",  5, 88, 92, 85),
            new Student(102, "Bhavana", "CSE",  5, 72, 68, 75),
            new Student(103, "Charan",  "IT",   5, 90, 85, 94),
            new Student(104, "Divya",   "IT",   5, 60, 55, 70),
            new Student(105, "Elango",  "ECE",  5, 78, 82, 80),
            new Student(106, "Farhana", "ECE",  5, 45, 52, 60),
            new Student(107, "Gokul",   "CSE",  5, 95, 91, 97),
            new Student(108, "Harini",  "AI&DS",5, 81, 79, 85),
            new Student(109, "Ishwar",  "AI&DS",5, 70, 74, 68),
            new Student(110, "Janani",  "IT",   5, 76, 80, 77),
            new Student(111, "Kiran",   "EEE",  5, 66, 71, 64)
    );

    static Optional<Student> findById(int id) {
        return STUDENTS.stream().filter(s -> s.getId() == id).findFirst();
    }

    static String buildDepartmentReport() {
        Map<String, List<Student>> byDept = STUDENTS.stream()
                .collect(Collectors.groupingBy(Student::getDepartment, TreeMap::new, Collectors.toList()));

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-8s %-6s %-9s %-8s %s%n",
                "DEPT", "COUNT", "AVG %", "TOPPER", "TOP TOTAL"));

        byDept.forEach((dept, list) -> {
            double avg = list.stream().mapToDouble(Student::getPercentage).average().orElse(0);
            Student top = list.stream().max(Comparator.comparingInt(Student::getTotal)).orElseThrow();
            sb.append(String.format("%-8s %-6d %-9.2f %-8s %d%n",
                    dept, list.size(), avg, top.getName(), top.getTotal()));
        });
        return sb.toString();
    }

    public static void main(String[] args) {

        System.out.println("===== ALL STUDENTS =====");
        STUDENTS.forEach(System.out::println);                       // method reference

        Predicate<Student> above75 = s -> s.getPercentage() > 75;
        List<Student> distinction = STUDENTS.stream()
                .filter(above75)
                .toList();                                           // unmodifiable list (Java 16+)
        System.out.println("\n===== STUDENTS ABOVE 75% =====");
        distinction.forEach(System.out::println);

        double avgMarks = STUDENTS.stream()
                .mapToDouble(Student::getTotal)
                .average()
                .orElse(0.0);
        System.out.printf("%n===== AVERAGE TOTAL MARKS = %.2f =====%n", avgMarks);

        System.out.println("\n===== TOPPER (HIGHEST TOTAL) =====");
        STUDENTS.stream()
                .max(Comparator.comparingInt(Student::getTotal))
                .ifPresent(System.out::println);

        System.out.println("\n===== GROUPED BY DEPARTMENT =====");
        Map<String, List<String>> grouped = STUDENTS.stream()
                .collect(Collectors.groupingBy(Student::getDepartment, TreeMap::new,
                        Collectors.mapping(Student::getName, Collectors.toList())));
        grouped.forEach((dept, names) -> System.out.println(dept + " -> " + names));

        System.out.println("\n===== SORTED BY TOTAL (HIGH TO LOW) =====");
        STUDENTS.stream()
                .sorted(Comparator.comparingInt(Student::getTotal).reversed())
                .forEach(s -> System.out.println(s.getName() + " - " + s.getTotal()));

        System.out.println("\n===== OPTIONAL LOOKUP =====");
        System.out.println(findById(103).map(Student::getName).orElse("Student not found"));
        System.out.println(findById(999).map(Student::getName).orElse("Student not found"));

        System.out.println("\n===== DEPARTMENT-WISE PERFORMANCE REPORT (async) =====");
        CompletableFuture<String> reportFuture =
                CompletableFuture.supplyAsync(StudentAnalytics::buildDepartmentReport)
                        .exceptionally(ex -> "Report failed: " + ex.getMessage());
        System.out.println("Report is being generated in " + "a background thread...");
        System.out.println(reportFuture.join());                    // wait for the result

        System.out.println("===== DEPARTMENT TOPPERS =====");
        STUDENTS.stream()
                .collect(Collectors.groupingBy(Student::getDepartment,
                        Collectors.maxBy(Comparator.comparingInt(Student::getTotal))))
                .values().stream()
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(Student::getDepartment))
                .forEach(s -> System.out.println(s.getDepartment() + " : " + s.getName()
                        + " (" + s.getTotal() + ")"));
    }
}