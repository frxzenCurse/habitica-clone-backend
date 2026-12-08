package com.pet.habits_spring.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private String confirm;
    private String timezone;
}
