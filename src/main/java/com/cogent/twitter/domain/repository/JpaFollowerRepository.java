package com.cogent.twitter.domain.repository;

import com.cogent.twitter.domain.entity.FollowerEntity;
import com.cogent.twitter.domain.entity.FollowerEntityId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaFollowerRepository extends JpaRepository<FollowerEntity, FollowerEntityId> {

    List<FollowerEntity> findByIdFollowerId(String followerId);

    List<FollowerEntity> findByIdFollowingId(String followingId);

    boolean existsByIdFollowerIdAndIdFollowingId(String followerId, String followingId);

    @Modifying
    @Query("DELETE FROM FollowerEntity f WHERE f.id.followerId = :followerId AND f.id.followingId = :followingId")
    void deleteByFollowerIdAndFollowingId(@Param("followerId") String followerId,
                                          @Param("followingId") String followingId);
}
