package com.pet.habits_spring.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pet.habits_spring.enums.Frequency;
import com.pet.habits_spring.model.History;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

@SuperBuilder
@Getter @Setter
@NoArgsConstructor
public class DailyDto extends TaskDto {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    private Integer streak = 0;
    private Map<String, Boolean> checklist = new HashMap<>();
    private Boolean collapseChecklist = false;
    @Enumerated(EnumType.STRING)
    private Frequency frequency = Frequency.WEEKLY;
    private Integer everyX = 1;
    private Integer dayOfMonth;
    private Integer weekOfMonth;
    private Boolean completed = false;
    private String repeatsOn = "dayOfMonth";
    private Set<DayOfWeek> repeat = EnumSet.allOf(DayOfWeek.class);
    private Boolean isDue;
    private List<History> history;
    private List<LocalDate> nextDue;
}
