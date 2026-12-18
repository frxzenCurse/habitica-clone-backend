package com.pet.habits_spring.service;

import com.pet.habits_spring.dto.StatisticsDto;
import com.pet.habits_spring.dto.TaskDto;
import com.pet.habits_spring.exceptions.InvalidDataException;
import com.pet.habits_spring.exceptions.TaskNotFoundException;
import com.pet.habits_spring.model.*;
import com.pet.habits_spring.repo.TaskOrderRepo;
import com.pet.habits_spring.repo.TaskRepo;
import com.pet.habits_spring.util.TaskMapper;
import com.pet.habits_spring.util.TaskScheduler;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepo taskRepo;
    private final TaskMapper taskMapper;
    private final UserService userService;
    private final TaskOrderRepo taskOrderRepo;

    public List<TaskDto> getUserTasks(String token) {
        User user = userService.findUserByToken(token);
        List<Task> tasks = taskRepo.findAllByUserIdOrderByPositionAscIdAsc(user.getId());

        return tasks.stream()
                .map(taskMapper::toDto)
                .toList();
    }

    public List<Task> getUserTasks(Long id) {
        return taskRepo.findAllByUserIdOrderByPositionAscIdAsc(id);
    }

    public TaskDto create(TaskDto request, String token) {
        User user = userService.findUserByToken(token);
        Task task = taskMapper.toEntity(request);
        task.setUser(user);
        if (task instanceof Daily daily) {
            task = updateDaily(daily);
        }
        Integer nextPos = taskRepo.getNextPositionForType(task.getClass());
        task.setPosition(nextPos);
        task = taskRepo.save(task);

        return taskMapper.toDto(task);
    }

    public TaskDto update(Long id, TaskDto request) {
        Task task = findById(id);
        taskMapper.updateEntityFromDto(task, request);

        if (task instanceof Daily daily) {
            task = updateDaily(daily);
        }

        return taskMapper.toDto(taskRepo.save(task));
    }

    public void delete(Long id) {
        if (taskRepo.existsById(id)) {
            taskRepo.deleteById(id);
        } else {
            throw new TaskNotFoundException("Задача с id: " + id + " не найдена!");
        }
    }

    // Задачи имеют максимальную серию в 60, то же самое и с историей
    public void scoreUp(Long id) {
        Task task = findById(id);

        if (task instanceof  Daily daily) {
            if (daily.isLastHistoryEquals(LocalDate.now())) {
                throw new InvalidDataException("Ежедневное задание за дату: " + LocalDate.now() + " уже выполнено");
            }
            daily.addHistory(new History(LocalDate.now().toString(), true, daily.getIsDue()));
            daily.setCompleted(true);
            Integer currentStreak = daily.getStreak();
            daily.setStreak(currentStreak < 60 ? currentStreak + 1 : currentStreak);
            taskRepo.save(daily);
        } else if (task instanceof Todo todo) {
            todo.setCompleted(true);
            todo.setCompletedDate(LocalDate.now());
            taskRepo.save(todo);
        } else if (task instanceof Habit habit) {
            Integer currentCounter = habit.getCounterUp();
            habit.setCounterUp(currentCounter < 60 ? currentCounter + 1 : currentCounter);
            updateHabitHistory(habit);
            taskRepo.save(habit);
        }
    }

    public void scoreDown(Long id) {
        Task task = findById(id);

        if (task instanceof  Daily daily) {
            if (!daily.isLastHistoryEquals(LocalDate.now())) {
                throw new InvalidDataException("Ежедневное задание за дату: " + LocalDate.now() + " не выполнено");
            }
            daily.removeLastHistory();
            daily.setCompleted(false);
            daily.setStreak(daily.getStreak() - 1);
            taskRepo.save(daily);
        } else if (task instanceof Todo todo) {
            todo.setCompleted(false);
            todo.setCompletedDate(null);
            taskRepo.save(todo);
        } else if (task instanceof Habit habit) {
            Integer currentCounter = habit.getCounterDown();
            habit.setCounterDown(currentCounter < 60 ? currentCounter + 1 : currentCounter);
            updateHabitHistory(habit);
            taskRepo.save(habit);
        }
    }

    @Transactional
    public void reorderTasks(List<Long> taskIds) {
        taskOrderRepo.updatePositions(taskIds);
    }

    public List<StatisticsDto> getUserTasksStatistics(String token) {
        User user = userService.findUserByToken(token);
        List<Task> tasks = taskRepo.findAllByUserIdOrderByPositionAscIdAsc(user.getId());
        List<StatisticsDto> statistics = new ArrayList<>();

        tasks.forEach(item -> {
            if (item instanceof Todo todo) {
                if (todo.getCompleted()) {
                    statistics.add(
                        new StatisticsDto(todo.getCompletedDate().toString(), "todo", todo.getTitle())
                    );
                }
            }
            if (item instanceof Daily daily) {
                List<StatisticsDto> dailyStats = daily.getHistory().stream()
                        .map(history -> new StatisticsDto(
                                history.getDate(), "daily", daily.getTitle(), history.getCompleted()
                        ))
                        .toList();
                statistics.addAll(dailyStats);
            }
            if (item instanceof Habit habit) {
                List<StatisticsDto> dailyStats = habit.getHistory().stream()
                        .map(history -> new StatisticsDto(
                                history.getDate(), "habit", habit.getTitle(),history.getScoreUp(), history.getScoreDown()
                        ))
                        .toList();
                statistics.addAll(dailyStats);
            }
        });

        return statistics;
    }

    public Task findById(Long id) {
        return taskRepo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Задачи с id: " + id + " не найдено!"));
    }

    public Task save(Task task) {
        return taskRepo.save(task);
    }

    public void saveAll(List<Task> tasks) {
        taskRepo.saveAll(tasks);
    }

    public Daily updateDaily(Daily daily) {
        boolean isDue = TaskScheduler.shouldDo(daily, LocalDate.now());
        daily.setIsDue(isDue);
        daily.setNextDue(getNextDue(daily));

        return daily;
    }

    public List<History> preenHistory(List<History> histories) {
        while (histories.size() > 60) {
            histories.remove(0);
        }

        return histories;
    }

    private void updateHabitHistory(Habit habit) {
        History history = new History(
                LocalDate.now().toString(), habit.getCounterUp(), habit.getCounterDown()
        );
        if (habit.isLastHistoryEquals(LocalDate.now())) {
            habit.setLastHistory(history);
        } else {
            habit.addHistory(history);
        }
    }

    private List<LocalDate> getNextDue(@NonNull Daily daily) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = daily.getStartDate();
        int everyX = daily.getEveryX();

        switch (daily.getFrequency()) {
            case DAILY -> {
                long daysBetween = ChronoUnit.DAYS.between(startDate, now);
                long steps = (long) Math.ceil((double) daysBetween / everyX);

                LocalDate nextDate = startDate.plusDays(steps * everyX);
                List<LocalDate> nextDue = new ArrayList<>(List.of(nextDate));

                for (int i = 0; i < 5; i++) {
                    nextDate = nextDate.plusDays(everyX);
                    nextDue.add(nextDate);
                }

                return nextDue;
            }
            case WEEKLY -> {
                Set<DayOfWeek> targetDays = daily.getRepeat();
                if (daily.getRepeat().isEmpty()) {
                    return new ArrayList<>();
                }
                LocalDate startWeek = startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate currentWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

                long weeksBetween = ChronoUnit.WEEKS.between(startWeek, currentWeek);
                long steps = (long) Math.ceil((double) weeksBetween / everyX);

                LocalDate nextWeek = startDate.plusWeeks(steps * everyX);
                List<LocalDate> nextDue = new ArrayList<>();

                while (nextDue.size() < 6) {
                    for (DayOfWeek day : targetDays) {
                        LocalDate currentDate = nextWeek.with(TemporalAdjusters.nextOrSame(day));

                        if (!currentDate.isBefore(now)) {
                            nextDue.add(currentDate);
                        }
                    }
                    nextWeek = nextWeek.plusWeeks(everyX);
                }
                nextDue.sort(Comparator.naturalOrder());

                return nextDue;
            }
            case MONTHLY -> {
                LocalDate startMonth = startDate.with(TemporalAdjusters.firstDayOfMonth());
                LocalDate currentMonth = now.with(TemporalAdjusters.firstDayOfMonth());

                long monthBetween = ChronoUnit.MONTHS.between(startMonth, currentMonth);
                long steps = (long) Math.ceil((double) monthBetween / everyX);

                LocalDate nextMonth = startMonth.plusMonths(steps * everyX);
                List<LocalDate> nextDue = new ArrayList<>();

                if (daily.getDayOfMonth() != null) {
                    nextMonth = nextMonth.withDayOfMonth(Math.min(startDate.getDayOfMonth(), currentMonth.lengthOfMonth()));

                    for (int i = 0; i < 6; i++) {
                        nextDue.add(nextMonth);
                        nextMonth = nextMonth.plusMonths(everyX);
                    }
                }

                if (daily.getWeekOfMonth() != null && !daily.getRepeat().isEmpty()) {
                    for (int i = 0; i < 6; i++) {
                        nextMonth = nextMonth.with(
                                TemporalAdjusters.dayOfWeekInMonth(daily.getWeekOfMonth(), daily.getRepeat().iterator().next())
                        );
                        nextDue.add(nextMonth);
                        nextMonth = nextMonth.plusMonths(everyX);
                    }
                }

                return nextDue;
            }
        }

        return new ArrayList<>();
    }
}
