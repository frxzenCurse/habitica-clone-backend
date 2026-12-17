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
    private String title;
    private String type;
    private Boolean completed;
    private Integer scoreUp;
    private Integer scoreDown;

    public StatisticsDto(String date, String type, String title) {
        this.date = date;
        this.type = type;
        this.title = title;
        this.completed = true;
    }

    public StatisticsDto(String date, String type, String title, Boolean completed) {
        this.date = date;
        this.type = type;
        this.title = title;
        this.completed = completed;
    }

    public StatisticsDto(String date, String type, String title, Integer scoreUp, Integer scoreDown) {
        this.date = date;
        this.type = type;
        this.title = title;
        this.scoreUp = scoreUp;
        this.scoreDown = scoreDown;
    }
}
