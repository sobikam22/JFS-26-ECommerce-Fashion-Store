
import java.util.List;

class Employee {
    private String name;
    private String department;
    private double salary;

    public Employee(String name, String department, double salary) {
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public double getSalary() {
        return salary;
    }

    @Override
    public String toString() {
        return name + " - " + department + " - " + salary;
    }
}

public class StreamPipelineLab {

    public static void main(String[] args) {

        List<Employee> employees = List.of(
            new Employee("Arun", "IT", 40000),
            new Employee("Bala", "IT", 50000),
            new Employee("Divya", "IT", 45000),
            new Employee("Kavin", "HR", 35000),
            new Employee("Priya", "HR", 30000)
        );

        // Pipeline 1: Filter employees and sort their names
        List<String> highSalaryEmployees = employees.stream()
            .filter(e -> e.getSalary() > 40000)
            .map(Employee::getName)
            .sorted()
            .toList();

        System.out.println("Pipeline 1 - Employees earning above 40000:");
        System.out.println(highSalaryEmployees);

        // Pipeline 2: Create updated employee objects without modifying originals
        List<Employee> updatedEmployees = employees.stream()
            .filter(e -> e.getSalary() > 30000)
            .map(e -> new Employee(
                e.getName(),
                e.getDepartment(),
                e.getSalary() * 1.10
            ))
            .toList();

        System.out.println("\nPipeline 2 - Updated employee salaries:");
        updatedEmployees.forEach(System.out::println);

        System.out.println("\nOriginal employee salaries:");
        employees.forEach(System.out::println);

        // Pipeline 3: Calculate average IT department salary
        double averageSalary = employees.stream()
            .filter(e -> e.getDepartment().equals("IT"))
            .mapToDouble(Employee::getSalary)
            .average()
            .orElse(0.0);

        System.out.println("\nPipeline 3 - Average IT salary:");
        System.out.println(averageSalary);
    }
}
