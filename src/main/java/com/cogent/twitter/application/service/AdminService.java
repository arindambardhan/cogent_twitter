package com.cogent.twitter.application.service;

import com.cogent.twitter.application.dto.response.UserResponse;
import com.cogent.twitter.domain.entity.ReadUserDTO;
import com.cogent.twitter.domain.entity.UserEntity;
import com.cogent.twitter.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository userRepository;

    public List<UserResponse> getAllUsers() {
        return userRepository.allUsers(Pageable.ofSize(10))
                .stream()
                .map(this::toUserResponse)
                .toList();
    }

    public void deactivateUser(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        user.setActive(false);
    }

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
