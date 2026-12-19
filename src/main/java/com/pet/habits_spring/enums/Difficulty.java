package com.pet.habits_spring.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Difficulty {
    TRIVIAL(1),
    EASY(2),
    NORMAL(3),
    HARD(4);

    private final int value;

    @JsonValue
    public String toLower() {
        return this.name().toLowerCase();
    }
}
