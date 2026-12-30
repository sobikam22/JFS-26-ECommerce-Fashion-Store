package day38.srp;

public class Demo {
    public static void main(String[] args) {
        EmployeeRecord employee = new EmployeeRecord("Asha");
        new EmployeeRepository().save(employee);
        new EmployeeReport().print(employee);
        new EmployeeEmailService().send(employee);
    }
}
