package com.pet.habits_spring.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Getter @Setter
@NoArgsConstructor
@SuperBuilder
public class TodoDto extends TaskDto {
    private Boolean completed = false;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate completeBefore;
    private Map<String, Boolean> checklist = new HashMap<>();
    private Boolean collapseChecklist = false;
}
