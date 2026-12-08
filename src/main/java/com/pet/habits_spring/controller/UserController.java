package com.pet.habits_spring.controller;

import com.pet.habits_spring.dto.UserResponse;
import com.pet.habits_spring.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/")
    public ResponseEntity<UserResponse> getUser(Principal principal) {
        return ResponseEntity.ok(userService.findByUsername(principal.getName()).convertToResponse());
    }
}
