import java.util.List;

public class Exercise2Average {

    public static void main(String[] args) {
        List<Integer> marks = List.of(42, 67, 81, 49, 90);

        double average = marks.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);

        System.out.println("Marks   : " + marks);
        System.out.println("Average : " + average);
    }
}