package com.cogent.twitter.application.service;

import com.cogent.twitter.application.dto.response.UserResponse;
import com.cogent.twitter.domain.entity.ReadUserDTO;
import com.cogent.twitter.domain.repository.FollowerRepository;
import com.cogent.twitter.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository userRepository;
    private final FollowerRepository followerRepository;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAllWithCounts().stream()
                .map(this::toUserResponse)
                .toList();
    }

//    public ResponseCode deactivateUser(String username) {
//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
//        user.setActive(false);
//        userRepository.save(user);
//        return ResponseCode.of("USER_DEACTIVATED");
//    }

    private UserResponse toUserResponse(ReadUserDTO user) {
        return new UserResponse(
                user.getBio(),
                user.getUsername(),
                user.getDisplayName(),
                user.getFollowersCount(),
                user.getFollowingCount()
        );
    }
}
