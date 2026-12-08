package com.pet.habits_spring.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor @NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class History {
    private String date;
    private Boolean completed;
    private Boolean isDue;
    private Integer scoreUp;
    private Integer scoreDown;

    public History(String date, Boolean completed, Boolean isDue) {
        this.date = date;
        this.completed = completed;
        this.isDue = isDue;
    }

    public History(String date, Integer scoreUp, Integer scoreDown) {
        this.scoreDown = scoreDown;
        this.scoreUp = scoreUp;
        this.date = date;
    }
}
