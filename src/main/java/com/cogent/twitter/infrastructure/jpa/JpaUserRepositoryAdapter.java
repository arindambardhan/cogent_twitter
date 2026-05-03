package com.cogent.twitter.infrastructure.jpa;

import com.cogent.twitter.domain.entity.UserEntity;
import com.cogent.twitter.domain.model.User;
import com.cogent.twitter.domain.repository.JpaUserRepository;
import com.cogent.twitter.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapts {@link JpaUserRepository} (Spring Data JPA) to the domain
 * {@link UserRepository} interface, mapping between {@link UserEntity}
 * and {@link User} so the domain layer stays free of JPA annotations.
 */
@Repository
@RequiredArgsConstructor
public class
JpaUserRepositoryAdapter implements UserRepository {

    private final JpaUserRepository jpa;

    @Override
    public User save(User user) {
        return toDomain(jpa.save(toEntity(user)));
    }

    @Override
    public Optional<User> findById(String id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpa.findByUsernameIgnoreCase(username).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpa.findByEmailIgnoreCase(email).map(this::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpa.existsByUsernameIgnoreCase(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpa.existsByEmailIgnoreCase(email);
    }

    private UserEntity toEntity(User u) {
        return UserEntity.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .phone(u.getPhone())
                .displayName(u.getDisplayName())
                .passwordHash(u.getPasswordHash())
                .role(u.getRole())
                .dateOfBirth(u.getDateOfBirth())
                .bio(u.getBio())
                .createdAt(u.getCreatedAt())
                .active(u.isActive())
                .build();
    }

    private User toDomain(UserEntity e) {
        return User.builder()
                .id(e.getId())
                .username(e.getUsername())
                .email(e.getEmail())
                .phone(e.getPhone())
                .displayName(e.getDisplayName())
                .passwordHash(e.getPasswordHash())
                .role(e.getRole())
                .dateOfBirth(e.getDateOfBirth())
                .bio(e.getBio())
                .createdAt(e.getCreatedAt())
                .active(e.isActive())
                .build();
    }
}
