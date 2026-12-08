package com.pet.habits_spring.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
