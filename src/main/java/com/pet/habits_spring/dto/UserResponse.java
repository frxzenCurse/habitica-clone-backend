package com.pet.habits_spring.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.habits_spring.model.Tag;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private int hp;
    private int maxHp;
    private int exp;
    private int expToNextLvl;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registrationDate;
    private List<Tag> tags;
    private Instant lastCron;
    private String timezone;
}
