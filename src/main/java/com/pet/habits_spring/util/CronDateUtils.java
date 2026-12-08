package com.pet.habits_spring.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public class CronDateUtils {

    public static LocalDate getGameDate(Instant instant, ZoneId zoneId) {
        return instant.atZone(zoneId)
                .toLocalDate();
    }

    public static long getDaysMissed(Instant lastCron, Instant now, String timezone) {
        ZoneId zoneId = ZoneId.of(timezone);
        LocalDate lastGameDate = getGameDate(lastCron, zoneId);
        LocalDate currentGameDate = getGameDate(now, zoneId);

        long days = ChronoUnit.DAYS.between(lastGameDate, currentGameDate);
        return Math.max(0, days);
    }
}
