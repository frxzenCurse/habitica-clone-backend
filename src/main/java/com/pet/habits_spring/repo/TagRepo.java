package com.pet.habits_spring.repo;

import com.pet.habits_spring.model.Tag;
import com.pet.habits_spring.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagRepo extends JpaRepository<Tag,Long> {
    List<Tag> findAllByUserId(Long userId);
}
