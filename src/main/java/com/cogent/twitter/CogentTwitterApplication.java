package com.cogent.twitter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Cogent Twitter MVP.
 *
 * Run with:
 *   ./gradlew bootRun
 *
 * The application starts on port 8080.
 * On first boot, an admin account is seeded automatically (see DataInitializer).
 *
 * Default admin credentials (change in application.properties):
 *   username: admin
 *   password: Admin@123
 */
@SpringBootApplication
public class CogentTwitterApplication {

    public static void main(String[] args) {
        SpringApplication.run(CogentTwitterApplication.class, args);
    }
}