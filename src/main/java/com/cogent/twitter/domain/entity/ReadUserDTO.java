package com.cogent.twitter.domain.entity;

import java.time.LocalDateTime;

public interface ReadUserDTO {

    String getBio();

    String getUsername();

    String getDisplayName();

    LocalDateTime getCreatedAt();

    int getFollowersCount();

    int getFollowingCount();
}
