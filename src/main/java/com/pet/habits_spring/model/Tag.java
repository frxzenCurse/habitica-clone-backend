package com.pet.habits_spring.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pet.habits_spring.dto.TagResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "tags")
@Data
@AllArgsConstructor @NoArgsConstructor
@Builder
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;
    @ManyToMany(mappedBy = "tags")
    @JsonIgnore
    private List<Task> tasks;

    public TagResponse toResponse() {
        return new TagResponse(this.id, this.name);
    }
}
