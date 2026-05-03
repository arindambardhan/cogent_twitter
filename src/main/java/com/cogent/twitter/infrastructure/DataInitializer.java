//package com.cogent.twitter.infrastructure;
//
//import com.cogent.twitter.domain.factory.UserFactory;
//import com.cogent.twitter.domain.model.User;
//import com.cogent.twitter.domain.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
///**
// * Runs once after the Spring context is ready.
// * Seeds the admin account if it does not already exist.
// *
// * Credentials are driven by application.properties so they can be
// * overridden via environment variables in any deployment environment.
// */
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class DataInitializer implements ApplicationRunner {
//
//    private final UserRepository  userRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    @Value("${app.admin.username}")
//    private String adminUsername;
//
//    @Value("${app.admin.password}")
//    private String adminPassword;
//
//    @Value("${app.admin.email}")
//    private String adminEmail;
//
//    @Value("${app.admin.display-name}")
//    private String adminDisplayName;
//
//    @Override
//    public void run(ApplicationArguments args) {
//        if (userRepository.existsByUsername(adminUsername)) {
//            log.info("Admin account '{}' already exists — skipping seed.", adminUsername);
//            return;
//        }
//
//        User admin = UserFactory.createAdminUser(
//                adminUsername,
//                adminEmail,
//                adminDisplayName,
//                passwordEncoder.encode(adminPassword)
//        );
//
//        userRepository.save(admin);
//        log.info("Admin account '{}' created successfully.", adminUsername);
//    }
//}