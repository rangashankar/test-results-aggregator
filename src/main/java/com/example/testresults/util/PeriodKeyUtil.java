package com.example.testresults.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;

public final class PeriodKeyUtil {
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private PeriodKeyUtil() {
    }

    public static String dayKey(Instant runAt) {
        LocalDate date = LocalDate.ofInstant(runAt, ZoneOffset.UTC);
        return DAY_FORMAT.format(date);
    }

    public static String dayKey(LocalDate date) {
        return DAY_FORMAT.format(date);
    }

    public static String monthKey(Instant runAt) {
        LocalDate date = LocalDate.ofInstant(runAt, ZoneOffset.UTC);
        return MONTH_FORMAT.format(date);
    }

    public static String monthKey(LocalDate date) {
        return MONTH_FORMAT.format(date);
    }

    public static String weekKey(Instant runAt) {
        LocalDate date = LocalDate.ofInstant(runAt, ZoneOffset.UTC);
        WeekFields weekFields = WeekFields.ISO;
        int week = date.get(weekFields.weekOfWeekBasedYear());
        int weekYear = date.get(weekFields.weekBasedYear());
        return String.format("%d-W%02d", weekYear, week);
    }

    public static String weekKey(LocalDate date) {
        WeekFields weekFields = WeekFields.ISO;
        int week = date.get(weekFields.weekOfWeekBasedYear());
        int weekYear = date.get(weekFields.weekBasedYear());
        return String.format("%d-W%02d", weekYear, week);
    }
}
