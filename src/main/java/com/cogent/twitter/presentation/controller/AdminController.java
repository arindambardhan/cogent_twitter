package com.cogent.twitter.presentation.controller;

import com.cogent.twitter.application.dto.response.ApiResponse;
import com.cogent.twitter.application.dto.response.PagedResponse;
import com.cogent.twitter.application.dto.response.TweetResponse;
import com.cogent.twitter.application.dto.response.UserResponse;
import com.cogent.twitter.application.service.TweetService;
import com.cogent.twitter.domain.model.User;
import com.cogent.twitter.domain.repository.FollowerRepository;
import com.cogent.twitter.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin-only endpoints.  Path-level guard (/api/admin/**) applied in
 * SecurityConfig; method-level @PreAuthorize adds an explicit audit trail.
 * <p>
 * GET    /api/admin/users                 → list all accounts
 * DELETE /api/admin/users/{username}      → deactivate (soft-delete) a user
 * GET    /api/admin/tweets                → all tweets, no visibility filter
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository     userRepository;
    private final FollowerRepository followerRepository;
    private final TweetService       tweetService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
                .map(this::toUserResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Soft-delete: sets is_active = false so the user cannot log in,
     * but their data (tweets, follow graph) is preserved for audit.
     */
    @DeleteMapping("/users/{username}")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        user.setActive(false);
        userRepository.save(user);

        return ResponseEntity.ok(
                ApiResponse.success("Account @" + username + " has been deactivated.", null));
    }

    @GetMapping("/tweets")
    public ResponseEntity<ApiResponse<PagedResponse<TweetResponse>>> getAllTweets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<TweetResponse> tweets = tweetService.getAllTweets(page, size);
        return ResponseEntity.ok(ApiResponse.success(tweets));
    }

    private UserResponse toUserResponse(User user) {
        int followers = followerRepository.findByFollowingId(user.getId()).size();
        int following = followerRepository.findByFollowerId(user.getId()).size();

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .bio(user.getBio())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .followersCount(followers)
                .followingCount(following)
                .build();
    }
}