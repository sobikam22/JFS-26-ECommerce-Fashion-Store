package day38.dip;

// Violation: high-level service creates and tightly couples itself to a concrete dependency.
class MySqlUserStore {
    void save(String username) {
        System.out.println("Saving " + username + " in MySQL");
    }
}

class RegistrationService {
    private final MySqlUserStore store = new MySqlUserStore();

    void register(String username) {
        store.save(username);
    }
}
