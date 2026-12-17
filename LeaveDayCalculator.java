package com.attendrix.app.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

public final class LeaveDayCalculator {
    private LeaveDayCalculator() {
    }

    public static int bitFor(LocalDate date) {
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return 0;
        }
        return date.getDayOfWeek().getValue();
    }

    public static boolean isWeeklyOff(LocalDate date, int weeklyOffMask) {
        return (weeklyOffMask & (1 << bitFor(date))) != 0;
    }

    public static boolean isNonWorking(LocalDate date, int weeklyOffMask, Set<LocalDate> holidays) {
        return isWeeklyOff(date, weeklyOffMask) || (holidays != null && holidays.contains(date));
    }

    public static double countDays(
            LocalDate start,
            LocalDate end,
            boolean halfDay,
            int weeklyOffMask,
            Set<LocalDate> holidays) {
        if (start == null || end == null || end.isBefore(start)) {
            return 0d;
        }
        if (halfDay) {
            if (!start.equals(end) || isNonWorking(start, weeklyOffMask, holidays)) {
                return 0d;
            }
            return 0.5d;
        }
        double days = 0d;
        for (LocalDate cursor = start; !cursor.isAfter(end); cursor = cursor.plusDays(1)) {
            if (!isNonWorking(cursor, weeklyOffMask, holidays)) {
                days += 1d;
            }
        }
        return days;
    }
}
