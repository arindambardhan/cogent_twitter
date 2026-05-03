package com.cogent.twitter.domain.repository;

import com.cogent.twitter.domain.entity.TweetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link TweetEntity}.
 */
public interface JpaTweetRepository extends JpaRepository<TweetEntity, String> {

    List<TweetEntity> findByAuthorIdOrderByCreatedAtDesc(String authorId);
}
