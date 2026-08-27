package com.example.spamdetector;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class SpamDetectorApplicationTests {

    @Test
    void contextLoads() {
        // Verifies Spring application context and all beans load correctly
    }
}
