package com.example.spamdetector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

/**
 * Main Spring Boot Application Entry Point for Email Spam Detection System.
 */
@SpringBootApplication
public class SpamDetectorApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(SpamDetectorApplication.class, args);
        Environment env = context.getEnvironment();
        String port = env.getProperty("server.port", "8081");

        System.out.println("===============================================================");
        System.out.println("🚀 Email Spam Detection System Started Successfully!");
        System.out.println("🌐 Open your browser at: http://localhost:" + port);
        System.out.println("===============================================================");
    }
}
