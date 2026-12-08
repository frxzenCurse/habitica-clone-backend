package com.pet.habits_spring.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "todos")
@NoArgsConstructor @AllArgsConstructor
@SuperBuilder
@Getter @Setter
public class Todo extends Task {
    private Boolean completed = false;
    private LocalDate completeBefore;
}
