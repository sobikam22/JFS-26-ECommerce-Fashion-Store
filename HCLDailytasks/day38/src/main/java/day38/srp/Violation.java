package day38.srp;

// Violation: this class has several unrelated reasons to change.
class Employee {
    String name;

    Employee(String name) {
        this.name = name;
    }

    void saveToDatabase() {
        System.out.println("Saving " + name);
    }

    void printReport() {
        System.out.println("Employee report: " + name);
    }

    void sendEmail() {
        System.out.println("Email sent to " + name);
    }
}
