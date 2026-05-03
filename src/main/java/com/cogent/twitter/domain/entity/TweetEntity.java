package com.cogent.twitter.domain.entity;

import com.cogent.twitter.domain.model.Visibility;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * JPA entity for the tweets table.
 * author_id FK enforces the User 1:M Tweet relationship in the database.
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tweets")
public class TweetEntity {

    @Id
    @Column(length = 36, updatable = false, nullable = false)
    private String id;

    @Column(name = "author_id", nullable = false, length = 36, updatable = false)
    private String authorId;

    @Column(nullable = false, length = 280)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Visibility visibility;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
