package com.cogent.twitter.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Getter
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class FollowerEntityId implements Serializable {

    @Column(name = "follower_id", length = 36, nullable = false)
    private String followerId;

    @Column(name = "following_id", length = 36, nullable = false)
    private String followingId;
}
