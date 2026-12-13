package com.smarthome.rules;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Set;

/**
 * A recurring time of day, optionally limited to some days of the week (empty set = every day).
 */
public class Schedule {
    private final LocalTime time;
    private final Set<DayOfWeek> days;

    public Schedule(LocalTime time, DayOfWeek... days) {
        if (time == null) {
            throw new IllegalArgumentException("Schedule needs a time");
        }
        this.time = time.truncatedTo(ChronoUnit.MINUTES);
        this.days = EnumSet.noneOf(DayOfWeek.class);
        for (DayOfWeek d : days) {
            this.days.add(d);
        }
    }

    public LocalTime getTime() {
        return time;
    }

    public boolean isDueAt(LocalDateTime moment) {
        boolean dayOk = days.isEmpty() || days.contains(moment.getDayOfWeek());
        return dayOk && moment.toLocalTime().truncatedTo(ChronoUnit.MINUTES).equals(time);
    }

    public String describe() {
        return "at " + time + (days.isEmpty() ? " (daily)" : " on " + days);
    }

    @Override
    public String toString() {
        return describe();
    }
}
