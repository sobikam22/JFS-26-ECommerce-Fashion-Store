package day38.dip;

interface UserStore {
    void save(String username);
}

class MySqlUserStore implements UserStore {
    public void save(String username) {
        System.out.println("Saving " + username + " in MySQL");
    }
}

class InMemoryUserStore implements UserStore {
    public void save(String username) {
        System.out.println("Saving " + username + " in memory");
    }
}

class RegistrationService {
    private final UserStore store;

    // Constructor injection: the service depends on an abstraction.
    RegistrationService(UserStore store) {
        this.store = store;
    }

    void register(String username) {
        store.save(username);
    }
}
