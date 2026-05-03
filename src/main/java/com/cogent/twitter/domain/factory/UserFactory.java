package com.cogent.twitter.domain.factory;

import com.cogent.twitter.domain.model.Role;
import com.cogent.twitter.domain.model.User;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserFactory {

    public static User createRegularUser(String username,
                                         String email,
                                         String phone,
                                         String displayName,
                                         String passwordHash,
                                         LocalDate dateOfBirth,
                                         String bio) {
        return User.builder()
                .id(UUID.randomUUID().toString())
                .username(username)
                .email(email)
                .phone(phone)
                .displayName(displayName)
                .passwordHash(passwordHash)
                .role(Role.USER)
                .dateOfBirth(dateOfBirth)
                .bio(bio != null ? bio : "")
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();
    }

    public static User createAdminUser(String username,
                                        String email,
                                        String displayName,
                                        String passwordHash) {
        return User.builder()
                .id(UUID.randomUUID().toString())
                .username(username)
                .email(email)
                .phone(null)
                .displayName(displayName)
                .passwordHash(passwordHash)
                .role(Role.ADMIN)
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .bio("System Administrator")
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();
    }
}