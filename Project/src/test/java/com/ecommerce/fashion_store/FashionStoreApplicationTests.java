package com.ecommerce.fashion_store;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Smoke test: the whole application context starts (all beans wire up).
// "test" profile = in-memory H2, so it passes on any machine without MySQL.
@SpringBootTest
@ActiveProfiles("test")
class FashionStoreApplicationTests {

    @Test
    void contextLoads() {
        // no assertions needed: the test fails if the context cannot start
    }
}
