package com.pet.habits_spring.model;

import com.pet.habits_spring.enums.Frequency;
import com.pet.habits_spring.exceptions.InvalidDataException;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "dailies")
@NoArgsConstructor @AllArgsConstructor
@Setter @Getter
@SuperBuilder
public class Daily extends Task {
    @Column(nullable = false)
    private LocalDate startDate;
    @Column
    private Integer streak = 0;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Frequency frequency = Frequency.WEEKLY;
    private Integer everyX = 1;
    private Integer dayOfMonth;
    private Integer weekOfMonth;
    private Boolean completed = false;
    private String repeatsOn = "dayOfMonth";
    private Boolean isDue = false;
    private List<LocalDate> nextDue;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<History> history = new ArrayList<>();
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Boolean> checklist = new HashMap<>();
    private Boolean collapseChecklist = false;
    @Column(name = "repeat_days", nullable = false)
    private Set<DayOfWeek> repeat = EnumSet.allOf(DayOfWeek.class);

    @PrePersist
    public void onCreate() {
        if (this.repeat == null || this.repeat.isEmpty()) {
            this.repeat = EnumSet.allOf(DayOfWeek.class);
        }

        if (this.checklist == null) {
            this.checklist = new HashMap<>();
        }
    }

    @Override
    public void scoreUp() {
        if (isLastHistoryEquals(LocalDate.now())) {
            throw new InvalidDataException("Ежедневное задание за дату: " + LocalDate.now() + " уже выполнено");
        }
        addHistory(new History(LocalDate.now().toString(), true, this.isDue));
        this.completed = true;
        this.setStreak(this.streak + 1);
    }

    @Override
    public void scoreDown() {
        if (!isLastHistoryEquals(LocalDate.now())) {
            throw new InvalidDataException("Ежедневное задание за дату: " + LocalDate.now() + " не выполнено");
        }
        removeLastHistory();
        this.completed = false;
        this.setStreak(this.streak - 1);
    }

    public void setStreak(Integer streak) {
        if (streak < 60 && streak > 0) {
            this.streak = streak;
        }
    }

    public void addHistory(History history) {
        this.history.add(history);
    }

    public Boolean isLastHistoryEquals(LocalDate date) {
        if (this.history == null || this.history.isEmpty()) {
            return false;
        }

        return this.history.get(this.history.size() - 1).getDate().equals(date.toString());
    }

    public void removeLastHistory() {
        if (!this.history.isEmpty()) {
            this.history.remove(this.history.size() - 1);
        }
    }
}
