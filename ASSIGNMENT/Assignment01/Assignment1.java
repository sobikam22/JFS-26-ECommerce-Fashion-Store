import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Assignment1 {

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

    public static void main(String[] args) {

        Predicate<Student> scoredFiftyOrAbove = s -> s.marks() >= 50;

        Function<Student, String> toDisplayString =
                s -> String.format("ID: %d | Name: %-8s | Marks: %d", s.id(), s.name(), s.marks());

        Consumer<String> printer = System.out::println;

        System.out.println("Students who scored 50 or above:");
        System.out.println("---------------------------------");
        STUDENTS.stream()
                .filter(scoredFiftyOrAbove)
                .map(toDisplayString)
                .forEach(printer);
    }
}