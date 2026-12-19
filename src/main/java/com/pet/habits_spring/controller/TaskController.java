package com.pet.habits_spring.controller;

import com.pet.habits_spring.dto.ReorderTasksRequest;
import com.pet.habits_spring.dto.StatisticsDto;
import com.pet.habits_spring.dto.TaskDto;
import com.pet.habits_spring.model.Task;
import com.pet.habits_spring.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/user")
    public ResponseEntity<List<TaskDto>> getUserTasks(@RequestHeader(value = "Authorization") String authHeader) {
        return ResponseEntity.ok(taskService.getUserTasks(authHeader));
    }

    @GetMapping("/user/statistics")
    public ResponseEntity<List<StatisticsDto>> getUserTasksStatistics(@RequestHeader(value = "Authorization") String authHeader) {
        return ResponseEntity.ok(taskService.getUserTasksStatistics(authHeader));
    }

    @PostMapping("/")
    public ResponseEntity<TaskDto> create(
            @RequestHeader(value = "Authorization") String authHeader,
            @Validated @RequestBody TaskDto request
    ) {
        return ResponseEntity.ok(taskService.create(request, authHeader));
    }

    @PostMapping("/{id}/score/up")
    public ResponseEntity<TaskDto> scoreUp(
            @RequestHeader(value = "Authorization") String authHeader,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(taskService.scoreUp(id, authHeader));
    }

    @PostMapping("/{id}/score/down")
    public ResponseEntity<TaskDto> scoreDown(
            @RequestHeader(value = "Authorization") String authHeader,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(taskService.scoreDown(id, authHeader));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> update(
            @PathVariable Long id,
            @Validated @RequestBody TaskDto request
    ) {
        return ResponseEntity.ok(taskService.update(id, request));
    }

    @PatchMapping("/reorder")
    public ResponseEntity<Void> reorderTasks(@RequestBody @Validated ReorderTasksRequest request) {
        taskService.reorderTasks(request.taskIds());
        return ResponseEntity.noContent().build(); // Возвращаем 204 No Content
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }
}
