package com.cogent.twitter.domain.repository;

import com.cogent.twitter.domain.model.Follower;

import java.util.List;

/**
 * Port for follower-relationship persistence.
 */
public interface FollowerRepository {

    Follower save(Follower follower);

    void delete(String followerId, String followingId);

    boolean exists(String followerId, String followingId);

    /** Returns all users that {@code followerId} is following. */
    List<Follower> findByFollowerId(String followerId);

    /** Returns all users that follow {@code followingId}. */
    List<Follower> findByFollowingId(String followingId);
}