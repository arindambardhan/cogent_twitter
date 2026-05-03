package com.cogent.twitter.domain.repository;

import com.cogent.twitter.domain.entity.UserEntity;
import com.cogent.twitter.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<Long, UserEntity> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
