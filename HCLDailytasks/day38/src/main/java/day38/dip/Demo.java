package day38.dip;

public class Demo {
    public static void main(String[] args) {
        RegistrationService service =
                new RegistrationService(new MySqlUserStore());
        service.register("asha");

        // A different implementation can be supplied without changing the service.
        RegistrationService testService =
                new RegistrationService(new InMemoryUserStore());
        testService.register("test-user");
    }
}
