package com.pet.habits_spring.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pet.habits_spring.dto.TagResponse;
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
