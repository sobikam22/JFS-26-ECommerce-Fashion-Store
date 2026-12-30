public class Main {
    public static void main(String[] args) {
        StudentRepository repository = new InMemoryStudentRepository();
        Student student = new Student("Test Student", "test@example.com", 1000);

        for (FeeStrategy strategy : new FeeStrategy[] {new RegularFee(), new ScholarshipFee()}) {
            RegistrationService service = new RegistrationService(
                    new StudentValidator(), repository, new EmailNotifier(), strategy);
            System.out.println(strategy.getClass().getSimpleName() + ": " + service.register(student));
        }
        System.out.println("Students stored: " + repository.count());
    }
}
