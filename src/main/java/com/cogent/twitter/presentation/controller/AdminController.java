package com.cogent.twitter.presentation.controller;

import com.cogent.twitter.application.dto.response.PagedResponse;
import com.cogent.twitter.application.dto.response.ResponseCode;
import com.cogent.twitter.application.dto.response.TweetResponse;
import com.cogent.twitter.application.dto.response.UserResponse;
import com.cogent.twitter.application.service.AdminService;
import com.cogent.twitter.application.service.TweetService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;
    private final TweetService tweetService;

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return adminService.getAllUsers();
    }

    @DeleteMapping("/users/{username}")
    public ResponseCode deactivateUser(@PathVariable String username) {
        return adminService.deactivateUser(username);
    }

    @GetMapping("/tweets")
    public PagedResponse<TweetResponse> getAllTweets(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return tweetService.getAllTweets(page, size);
    }
}
