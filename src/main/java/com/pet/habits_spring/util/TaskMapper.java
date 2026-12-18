package com.pet.habits_spring.util;

import com.pet.habits_spring.dto.DailyDto;
import com.pet.habits_spring.dto.HabitDto;
import com.pet.habits_spring.dto.TaskDto;
import com.pet.habits_spring.dto.TodoDto;
import com.pet.habits_spring.model.Daily;
import com.pet.habits_spring.model.Habit;
import com.pet.habits_spring.model.Task;
import com.pet.habits_spring.model.Todo;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskDto toDto(Task entity) {
        if (entity == null) {
            return null;
        }

        if (entity instanceof Todo todo) {
            return mapTodoToDto(todo);
        } else if (entity instanceof Daily daily) {
            return mapDailyToDto(daily);
        } else if (entity instanceof Habit habit) {
            return mapHabitToDto(habit);
        }

        throw new IllegalArgumentException("Неизвестный тип: " + entity.getClass());
    }

    public void updateEntityFromDto(Task existing, TaskDto dto) {
        if (existing instanceof Todo todo && dto instanceof TodoDto todoDto) {
            mapTodoToEntity(todo, todoDto);
        } else if (existing instanceof Daily daily && dto instanceof DailyDto dailyDto) {
            mapDailyToEntity(daily, dailyDto);
        } else if (existing instanceof Habit habit && dto instanceof HabitDto habitDto) {
            mapHabitToEntity(habit, habitDto);
        }
    }

    public Task toEntity(TaskDto dto) {
        if (dto == null) {
            return null;
        }

        if (dto instanceof TodoDto todoDto) {
            return mapTodoToEntity(new Todo(), todoDto);
        } else if (dto instanceof DailyDto dailyDto) {
            return mapDailyToEntity(new Daily(), dailyDto);
        } else if (dto instanceof HabitDto habitDto) {
            return mapHabitToEntity(new Habit(), habitDto);
        }

        throw new IllegalArgumentException("Неизвестный тип: " + dto.getClass());
    }

    private Todo mapTodoToEntity(Todo todo, TodoDto dto) {
        fillParentEntityFields(todo, dto);
        todo.setChecklist(dto.getChecklist());
        todo.setCollapseChecklist(dto.getCollapseChecklist());
        todo.setCompleteBefore(dto.getCompleteBefore());
        todo.setCompleted(dto.getCompleted());
        return todo;
    }

    private Daily mapDailyToEntity(Daily daily, DailyDto dto) {
        fillParentEntityFields(daily, dto);
        daily.setStartDate(dto.getStartDate());
        daily.setStreak(dto.getStreak());
        daily.setChecklist(dto.getChecklist());
        daily.setCollapseChecklist(dto.getCollapseChecklist());
        daily.setDayOfMonth(dto.getDayOfMonth());
        daily.setWeekOfMonth(dto.getWeekOfMonth());
        daily.setEveryX(dto.getEveryX());
        daily.setFrequency(dto.getFrequency());
        daily.setRepeat(dto.getRepeat());
        daily.setRepeatsOn(dto.getRepeatsOn());
        daily.setCompleted(dto.getCompleted());
        return daily;
    }

    private Habit mapHabitToEntity(Habit habit, HabitDto dto) {
        fillParentEntityFields(habit, dto);
        habit.setUp(dto.getUp());
        habit.setDown(dto.getDown());
        habit.setFrequency(dto.getFrequency());
        habit.setCounterDown(dto.getCounterDown());
        habit.setCounterUp(dto.getCounterUp());
        return habit;
    }

    private TodoDto mapTodoToDto(Todo entity) {
        TodoDto response = new TodoDto();
        fillParentDtoFields(entity, response);
        response.setCompleted(entity.getCompleted());
        response.setCompleteBefore(entity.getCompleteBefore());
        response.setChecklist(entity.getChecklist());
        response.setCollapseChecklist(entity.getCollapseChecklist());
        return response;
    }

    private DailyDto mapDailyToDto(Daily entity) {
        DailyDto response = new DailyDto();
        fillParentDtoFields(entity, response);
        response.setStartDate(entity.getStartDate());
        response.setStreak(entity.getStreak());
        response.setChecklist(entity.getChecklist());
        response.setCollapseChecklist(entity.getCollapseChecklist());
        response.setDayOfMonth(entity.getDayOfMonth());
        response.setWeekOfMonth(entity.getWeekOfMonth());
        response.setEveryX(entity.getEveryX());
        response.setFrequency(entity.getFrequency());
        response.setRepeat(entity.getRepeat());
        response.setRepeatsOn(entity.getRepeatsOn());
        response.setCompleted(entity.getCompleted());
        response.setIsDue(entity.getIsDue());
        response.setNextDue(entity.getNextDue());
        response.setHistory(entity.getHistory());
        return response;
    }

    private HabitDto mapHabitToDto(Habit entity) {
        HabitDto response = new HabitDto();
        fillParentDtoFields(entity, response);
        response.setUp(entity.getUp());
        response.setDown(entity.getDown());
        response.setCounterDown(entity.getCounterDown());
        response.setCounterUp(entity.getCounterUp());
        response.setHistory(entity.getHistory());
        response.setFrequency(entity.getFrequency());
        return response;
    }

    private void fillParentEntityFields(Task entity, TaskDto request) {
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setPosition(request.getPosition());
        entity.setCreatedAt(request.getCreatedAt());
        entity.setUpdatedAt(request.getUpdatedAt());
        entity.setTags(request.getTags());
    }

    private void fillParentDtoFields(Task entity, TaskDto response) {
        response.setId(entity.getId());
        response.setTitle(entity.getTitle());
        response.setPosition(entity.getPosition());
        response.setDescription(entity.getDescription());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        response.setTags(entity.getTags());
    }
}
