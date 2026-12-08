package com.pet.habits_spring.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum Frequency {
    DAILY, WEEKLY, MONTHLY;

    @JsonValue
    public String toLower() {
        return this.name().toLowerCase();
    }
}
