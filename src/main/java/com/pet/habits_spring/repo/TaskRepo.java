package com.pet.habits_spring.repo;

import com.pet.habits_spring.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepo extends JpaRepository<Task, Long> {
    List<Task> findAllByUserIdOrderByPositionAscIdAsc(Long userId);
    @Query("SELECT COALESCE(MAX(t.position), -1) + 1 FROM Task t WHERE TYPE(t) = :taskClass")
    Integer getNextPositionForType(@Param("taskClass") Class<? extends Task> taskClass);
}
