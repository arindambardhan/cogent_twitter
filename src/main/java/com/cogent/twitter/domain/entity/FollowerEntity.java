package com.cogent.twitter.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "followers")
public class FollowerEntity {

    @EmbeddedId
    private FollowerEntityId id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
