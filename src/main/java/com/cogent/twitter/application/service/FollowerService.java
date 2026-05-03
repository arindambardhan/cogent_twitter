//package com.cogent.twitter.application.service;
//
//import com.cogent.twitter.application.dto.response.UserResponse;
//import com.cogent.twitter.application.dto.response.ResponseCode;
//import com.cogent.twitter.domain.model.Follower;
//import com.cogent.twitter.domain.model.User;
//import com.cogent.twitter.domain.repository.FollowerRepository;
//import com.cogent.twitter.domain.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
///**
// * Handles follow / unfollow operations and follower/following lookups.
// */
//@Service
//@RequiredArgsConstructor
//public class FollowerService {
//
//    private final FollowerRepository followerRepository;
//    private final UserRepository userRepository;
//
//    // -------------------------------------------------------------------------
//    // Mutations
//    // -------------------------------------------------------------------------
//
//    public ResponseCode follow(String followerUsername, String targetUsername) {
//        User follower = loadUser(followerUsername);
//        User target = loadUser(targetUsername);
//
//        if (follower.getId().equals(target.getId())) {
//            throw new IllegalArgumentException("You cannot follow yourself.");
//        }
//
//        if (followerRepository.exists(follower.getId(), target.getId())) {
//            throw new IllegalStateException("You are already following @" + targetUsername + ".");
//        }
//
//        followerRepository.save(Follower.builder()
//                .followerId(follower.getId())
//                .followingId(target.getId())
//                .createdAt(LocalDateTime.now())
//                .build());
//
//        return ResponseCode.of("FOLLOW_ADDED");
//    }
//
//    public ResponseCode unfollow(String followerUsername, String targetUsername) {
//        User follower = loadUser(followerUsername);
//        User target = loadUser(targetUsername);
//
//        if (!followerRepository.exists(follower.getId(), target.getId())) {
//            throw new IllegalStateException("You are not following @" + targetUsername + ".");
//        }
//
//        followerRepository.delete(follower.getId(), target.getId());
//        return ResponseCode.of("FOLLOW_REMOVED");
//    }
//
//    // -------------------------------------------------------------------------
//    // Queries
//    // -------------------------------------------------------------------------
//
//    /**
//     * Users who follow {@code username}.
//     */
//    public List<UserResponse> getFollowers(String username) {
//        User user = loadUser(username);
//        return followerRepository.findByFollowingId(user.getId()).stream()
//                .map(f -> loadUser(f.getFollowerId()))
//                .map(this::toUserResponse)
//                .toList();
//    }
//
//    /**
//     * Users that {@code username} is following.
//     */
//    public List<UserResponse> getFollowing(String username) {
//        User user = loadUser(username);
//        return followerRepository.findByFollowerId(user.getId()).stream()
//                .map(f -> loadUser(f.getFollowingId()))
//                .map(this::toUserResponse)
//                .toList();
//    }
//
//    // -------------------------------------------------------------------------
//    // Helpers
//    // -------------------------------------------------------------------------
//
//    private User loadUser(String usernameOrId) {
//        return userRepository.findByUsername(usernameOrId)
//                .or(() -> userRepository.findById(usernameOrId))
//                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrId));
//    }
//
//    private UserResponse toUserResponse(User user) {
//        int followers = followerRepository.findByFollowingId(user.getId()).size();
//        int following = followerRepository.findByFollowerId(user.getId()).size();
//
//        return new UserResponse(
//                user.getId(),
//                user.getUsername(),
//                user.getDisplayName(),
//                user.getBio(),
//                user.getRole(),
//                user.getCreatedAt(),
//                followers,
//                following
//        );
//    }
//}