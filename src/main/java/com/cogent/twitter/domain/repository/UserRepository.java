package com.cogent.twitter.domain.repository;

import com.cogent.twitter.domain.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Port (interface) for user persistence.
 * Any storage adapter (Excel, DB, in-memory) must implement this.
 * Dependency-Inversion: services depend on this, not on Excel directly.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(String id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}