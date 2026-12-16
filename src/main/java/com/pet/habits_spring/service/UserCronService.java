package com.pet.habits_spring.service;

import com.pet.habits_spring.exceptions.UserNotFoundException;
import com.pet.habits_spring.model.*;
import com.pet.habits_spring.repo.UserRepo;
import com.pet.habits_spring.util.CronDateUtils;
import com.pet.habits_spring.util.TaskScheduler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCronService {

    private final UserRepo userRepo;
    private final TaskService taskService;

    @Transactional
    public void processCronIfNeeded(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с никнеймом " + username + " не был найден"));
        Instant now = Instant.now();
        long daysMissed = CronDateUtils.getDaysMissed(
                user.getLastCron(),
                now,
                user.getTimezone()
        );

        if (daysMissed == 0) return;

        int updatedRows = userRepo.tryAcquireCronLock(user.getId(), user.getLastCron(), now);
        if (updatedRows == 0) return;

        user.setLastCron(now);

        ZoneId zoneId = ZoneId.of(user.getTimezone());
        LocalDate currentGameDate = CronDateUtils.getGameDate(now, zoneId);
        List<Task> tasks = taskService.getUserTasks(user.getId());

        for (long i = daysMissed; i >= 1; i--) {
            LocalDate missedDate = currentGameDate.minusDays(i);
            processSingleMissedDay(tasks, missedDate);
        }

        tasks.forEach(item -> {
            if (item instanceof Daily daily) {
                Task task = taskService.updateDaily(daily);
                taskService.save(task);
            }
        });
    }

    private void processSingleMissedDay(List<Task> tasks, LocalDate date) {
        tasks.forEach(item -> {
            if (item instanceof Daily daily) {
                boolean isDue = TaskScheduler.shouldDo(daily, date);

                if (isDue && !daily.isLastHistoryEquals(date)) {
                    daily.setCompleted(false);
                    daily.setStreak(0);
                    daily.addHistory(new History(date.toString(), false, false));
                }
                daily.setHistory(taskService.preenHistory(daily.getHistory()));
                taskService.save(daily);
            }
            if (item instanceof Habit habit) {
                if (!habit.isLastHistoryEquals(date)) {
                    habit.setCounterDown(0);
                    habit.setCounterUp(0);
                    habit.addHistory(
                            new History(date.toString(), habit.getCounterUp(), habit.getCounterDown())
                    );
                }
                habit.setHistory(taskService.preenHistory(habit.getHistory()));
                taskService.save(habit);
            }
        });
    }
}
