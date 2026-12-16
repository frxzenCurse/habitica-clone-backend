package com.pet.habits_spring.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "habits")
@NoArgsConstructor @AllArgsConstructor
@SuperBuilder
@Setter @Getter
public class Habit extends Task {
    private Boolean up = false;
    private Boolean down = false;
    private Integer counterUp = 0;
    private Integer counterDown = 0;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<History> history = new ArrayList<>();

    public void addHistory(History history) {
        this.history.add(history);
    }

    public void setLastHistory(History history) {
        this.history.set(this.history.size() - 1, history);
    }

    public Boolean isLastHistoryEquals(LocalDate date) {
        if (this.history == null || this.history.isEmpty()) {
            return false;
        }

        return this.history.get(this.history.size() - 1).getDate().equals(date.toString());
    }
}
