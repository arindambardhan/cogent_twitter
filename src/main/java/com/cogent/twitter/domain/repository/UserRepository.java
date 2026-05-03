package com.cogent.twitter.domain.repository;

import com.cogent.twitter.domain.entity.ReadUserDTO;
import com.cogent.twitter.domain.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Long, UserEntity> {

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("""
            SELECT u.username                                                         AS username,
                   u.displayName                                                      AS displayName,
                   u.bio                                                              AS bio,
                   u.createdAt                                                        AS createdAt,
                   (SELECT COUNT(f) FROM FollowerEntity f WHERE f.id.followingId = u.id) AS followersCount,
                   (SELECT COUNT(fo) FROM FollowerEntity fo WHERE fo.id.followerId = u.id) AS followingCount
            FROM UserEntity u
            """)
    Page<ReadUserDTO> allUsers(Pageable pageable);
}
