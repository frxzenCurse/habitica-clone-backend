package com.pet.habits_spring.model;

import com.pet.habits_spring.enums.Frequency;
import jakarta.persistence.*;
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
    @Enumerated(EnumType.STRING)
    private Frequency frequency = Frequency.DAILY;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<History> history = new ArrayList<>();

    @Override
    public void scoreUp() {
        this.setCounterUp(this.counterUp + 1);
        updateHistory();
    }

    @Override
    public void scoreDown() {
        this.setCounterDown(this.counterDown + 1);
        updateHistory();
    }

    public void addHistory(History history) {
        this.history.add(history);
    }

    public void setLastHistory(History history) {
        this.history.set(this.history.size() - 1, history);
    }

    public History getLastHistory() {
        return this.history.get(this.history.size() - 1);
    }

    public Boolean isLastHistoryEquals(LocalDate date) {
        if (this.history == null || this.history.isEmpty()) {
            return false;
        }

        return this.history.get(this.history.size() - 1).getDate().equals(date.toString());
    }

    private void updateHistory() {
        History history = new History(
                LocalDate.now().toString(), this.counterUp, this.counterDown
        );
        if (isLastHistoryEquals(LocalDate.now())) {
            setLastHistory(history);
        } else {
            addHistory(history);
        }
    }

    public void setCounterUp(Integer counterUp) {
        if (counterUp < 60 && counterUp > 0) {
            this.counterUp = counterUp;
        }
    }

    public void setCounterDown(Integer counterDown) {
        if (counterDown < 60 && counterDown > 0) {
            this.counterDown = counterDown;
        }
    }
}
