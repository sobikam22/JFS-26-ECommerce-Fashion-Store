import java.util.HashMap;
import java.util.Map;

// BEFORE: one class validates, stores data and sends email (violates SRP)
public class RegistrationManager {
    private final Map<String, String> database = new HashMap<>();

    public void register(String name, String email) {
        if (name == null || name.isBlank() || email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid input");
        }
        database.put(email, name);
        System.out.println("Sending welcome email");
    }
}
