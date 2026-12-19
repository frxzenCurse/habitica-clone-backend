package com.pet.habits_spring.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pet.habits_spring.dto.UserResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private int level;
    @Column(nullable = false)
    private int hp = 50;
    @Column(nullable = false)
    private int maxHp = 50;
    @Column(nullable = false)
    private int exp = 0;
    @Column(nullable = false)
    private int expToNextLvl = 60;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime registrationDate;
    @OneToMany(mappedBy = "user")
    private List<Tag> tags;
    @OneToMany
    @JsonIgnore
    private List<Task> tasks;
    @Column(name = "last_cron", nullable = false)
    private Instant lastCron = Instant.now();
    @Column(name = "timezone", nullable = false)
    private String timezone = "UTC";

    public void gainExp(int amountXp) {
        this.exp += amountXp;
        if (this.exp >= this.expToNextLvl) {
            levelUp();
        }
    }

    public void lossExp(int amountXp) {
        this.exp -= amountXp;

        if (this.exp < 0) {
            levelDown(true);
        }
    }

    public void lossHp(int amountHp) {
        this.hp -= amountHp;

        if (this.hp <= 0) {
            levelDown(false);
        }
    }

    private void levelUp() {
        this.hp = 50;
        this.exp -= this.expToNextLvl;
        this.level += 1;
        this.expToNextLvl = calcNextLevelExp();
    }

    private void levelDown(Boolean hasZeroExp) {
        if (this.level > 1) {
            this.hp = 50;
            this.level -= 1;
            this.expToNextLvl = calcNextLevelExp();
            if (hasZeroExp) {
                this.exp = this.expToNextLvl + this.exp;
            }
        } else {
            if (hasZeroExp) {
                this.exp = 0;
            } else {
                this.hp = 0;
            }
        }
    }

    private int calcNextLevelExp() {
        if (this.level > 1) {
            return (this.level - 1) * 10 + 50;
        } else {
            return 50;
        }
    }

    public UserResponse convertToResponse() {
        return UserResponse.builder()
                .id(this.id)
                .username(this.username)
                .email(this.email)
                .registrationDate(this.registrationDate)
                .tags(tags)
                .lastCron(this.lastCron)
                .timezone(this.timezone)
                .build();
    }
}
