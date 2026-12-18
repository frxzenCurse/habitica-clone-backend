package com.pet.habits_spring.dto;

import com.pet.habits_spring.enums.Frequency;
import com.pet.habits_spring.model.History;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Getter @Setter
@NoArgsConstructor
public class HabitDto extends TaskDto {
    private Boolean up = false;
    private Boolean down = false;
    private Integer counterUp = 0;
    private Integer counterDown = 0;
    private List<History> history;
    private Frequency frequency = Frequency.DAILY;
}
