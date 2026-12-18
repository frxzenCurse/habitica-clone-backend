package com.pet.habits_spring.util;

import com.pet.habits_spring.model.Daily;
import com.pet.habits_spring.model.Habit;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

public class TaskScheduler {

    public static boolean shouldDo(Daily daily, LocalDate targetDate) {
        LocalDate startDate = daily.getStartDate();

        if (targetDate.isBefore(startDate) || daily.getEveryX() <= 0)
            return false;

        return switch (daily.getFrequency()) {
            case DAILY -> {
                long daysBetween = ChronoUnit.DAYS.between(startDate, targetDate);
                yield daysBetween % daily.getEveryX() == 0;
            }
            case WEEKLY -> {
                if (daily.getRepeat() == null || !daily.getRepeat().contains(targetDate.getDayOfWeek()))
                    yield false;

                LocalDate startWeek = startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate targetWeek = targetDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                long weeksBetween = ChronoUnit.WEEKS.between(startWeek, targetWeek);
                yield weeksBetween % daily.getEveryX() == 0;
            }
            case MONTHLY -> {
                long monthsBetween = ChronoUnit.MONTHS.between(
                        startDate.withDayOfMonth(1),
                        targetDate.withDayOfMonth(1)
                );
                if (monthsBetween % daily.getEveryX() != 0) yield  false;

                // 2. Режим А: Повторение по конкретному числу месяца (daysOfMonth)
                if (daily.getDayOfMonth() != null) {
                    int currentDay = targetDate.getDayOfMonth();
                    int lastDayOfCurrentMonth = targetDate.lengthOfMonth();

                    // Прямое совпадение числа (например, сегодня 15-е и в списке есть 15)
                    if (daily.getDayOfMonth() == currentDay) yield true;

                    // Обработка конца коротких месяцев (как в Habitica):
                    // Если задача стоит на 31-е число, а в феврале 28 дней — задача сработает 28-го числа
                    if (currentDay == lastDayOfCurrentMonth) {
                        yield daily.getDayOfMonth() > lastDayOfCurrentMonth;
                    }
                    yield  false;
                }

                // 3. Режим Б: Повторение по неделе месяца + дню недели (weeksOfMonth + repeatDays)
                if (daily.getWeekOfMonth() != null) {
                    if (daily.getRepeat() == null || !daily.getRepeat().contains(targetDate.getDayOfWeek()))
                        yield false;


                    // Формула Habitica: 1..7 число -> неделя 0; 8..14 -> неделя 1; 15..21 -> неделя 2 и т.д.
                    int currentWeekOfMonth = (int) Math.ceil(targetDate.getDayOfMonth() / 7.0) - 1;
                    yield  daily.getWeekOfMonth() == currentWeekOfMonth;
                }
                // Fallback (если оба списка пустые — берем число из startDate)
                int fallbackDay = Math.min(startDate.getDayOfMonth(), targetDate.lengthOfMonth());
                yield  targetDate.getDayOfMonth() == fallbackDay;
            }
        };
    }

    public static boolean shouldResetHabit(Habit habit, LocalDate targetDate) {
        String dateStr = habit.getLastHistory().getDate();
        LocalDate lastDate = LocalDate.parse(dateStr);

        return switch (habit.getFrequency()) {
            case DAILY -> {
                long daysBetween = ChronoUnit.DAYS.between(lastDate, targetDate);

                yield daysBetween > 0;
            }
            case WEEKLY -> {
                LocalDate startWeek = lastDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate targetWeek = targetDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                long weeksBetween = ChronoUnit.WEEKS.between(startWeek, targetWeek);

                yield weeksBetween > 0;
            }
            case MONTHLY -> {
                long monthsBetween = ChronoUnit.MONTHS.between(
                    lastDate.withDayOfMonth(1),
                    targetDate.withDayOfMonth(1)
                );

                yield monthsBetween > 0;
            }
        };
    }
}
