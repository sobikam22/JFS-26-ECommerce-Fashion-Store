package day38.srp;

class EmployeeRecord {
    final String name;

    EmployeeRecord(String name) {
        this.name = name;
    }
}

class EmployeeRepository {
    void save(EmployeeRecord employee) {
        System.out.println("Saving " + employee.name);
    }
}

class EmployeeReport {
    void print(EmployeeRecord employee) {
        System.out.println("Employee report: " + employee.name);
    }
}

class EmployeeEmailService {
    void send(EmployeeRecord employee) {
        System.out.println("Email sent to " + employee.name);
    }
}
