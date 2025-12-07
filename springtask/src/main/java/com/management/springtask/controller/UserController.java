package com.management.springtask.controller;

import com.management.springtask.model.User;
import com.management.springtask.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/me")
    public User getCurrentUser(org.springframework.security.core.Authentication authentication) {
        com.management.springtask.security.CustomUserDetails userDetails = (com.management.springtask.security.CustomUserDetails) authentication
                .getPrincipal();
        return userDetails.getUser();
    }
}
