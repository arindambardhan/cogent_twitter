package com.cogent.twitter.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Represents a directional follow relationship.
 * follower  → the user who presses "Follow"
 * following → the user being followed
 * Stored in followers.xlsx.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Follower {

    private String        followerId;   // who follows
    private String        followingId;  // who is being followed
    private LocalDateTime createdAt;
}