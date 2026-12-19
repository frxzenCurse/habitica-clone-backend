package com.pet.habits_spring.model;

import com.pet.habits_spring.exceptions.InvalidDataException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "todos")
@NoArgsConstructor @AllArgsConstructor
@SuperBuilder
@Getter @Setter
public class Todo extends Task {
    private Boolean completed = false;
    private LocalDate completeBefore;
    private LocalDate completedDate;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Boolean> checklist = new HashMap<>();
    private Boolean collapseChecklist = false;

    @PrePersist
    public void onCreate() {
        if (this.checklist == null) {
            this.checklist = new HashMap<>();
        }
    }

    @Override
    public void scoreUp() {
        if (this.completed) {
            throw new InvalidDataException("Задача " + this.getTitle() + " уже выполнена");
        }
        this.completed = true;
        this.completedDate = LocalDate.now();
    }

    @Override
    public void scoreDown() {
        if (!this.completed) {
            throw new InvalidDataException("Задача " + this.getTitle() + " не выполнена");
        }
        this.completed = false;
        this.completedDate = null;
    }
}
