package com.pet.habits_spring.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor @NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatisticsDto {
    private String date;
    private String type;
    private Boolean completed;
    private Integer scoreUp;
    private Integer scoreDown;

    public StatisticsDto(String date, String type) {
        this.date = date;
        this.type = type;
        this.completed = true;
    }

    public StatisticsDto(String date, String type, Boolean completed) {
        this.date = date;
        this.type = type;
        this.completed = completed;
    }

    public StatisticsDto(String date, String type, Integer scoreUp, Integer scoreDown) {
        this.date = date;
        this.type = type;
        this.scoreUp = scoreUp;
        this.scoreDown = scoreDown;
    }
}
