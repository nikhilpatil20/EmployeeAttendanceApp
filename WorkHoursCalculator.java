package com.attendrix.app.util;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;

public final class WorkHoursCalculator {
    public static final class Result {
        public final int workMinutes;
        public final int lateMinutes;
        public final int earlyMinutes;
        public final int overtimeMinutes;

        public Result(int workMinutes, int lateMinutes, int earlyMinutes, int overtimeMinutes) {
            this.workMinutes = workMinutes;
            this.lateMinutes = lateMinutes;
            this.earlyMinutes = earlyMinutes;
            this.overtimeMinutes = overtimeMinutes;
        }
    }

    private WorkHoursCalculator() {
    }

    public static Result calculate(
            long punchInMillis,
            long punchOutMillis,
            int breakMinutes,
            int shiftStartMinute,
            int shiftEndMinute,
            int graceMinutes,
            ZoneId zoneId,
            boolean nonWorkingDay) {
        if (punchOutMillis < punchInMillis) {
            throw new IllegalArgumentException("Punch-out is earlier than punch-in");
        }
        int gross = (int) Math.max(0L, (punchOutMillis - punchInMillis) / 60_000L);
        int work = Math.max(0, gross - Math.max(0, breakMinutes));
        if (nonWorkingDay) {
            return new Result(work, 0, 0, work);
        }
        ZonedDateTime in = Instant.ofEpochMilli(punchInMillis).atZone(zoneId);
        ZonedDateTime out = Instant.ofEpochMilli(punchOutMillis).atZone(zoneId);
        int inMinute = in.getHour() * 60 + in.getMinute();
        int outMinute = out.getHour() * 60 + out.getMinute();
        boolean overnight = shiftEndMinute <= shiftStartMinute;
        int lateLimit = shiftStartMinute + Math.max(0, graceMinutes);
        int late = 0;
        int early = 0;
        int overtime = 0;
        if (!overnight) {
            late = Math.max(0, inMinute - lateLimit);
            if (out.toLocalDate().equals(in.toLocalDate())) {
                if (outMinute < shiftEndMinute) {
                    early = shiftEndMinute - outMinute;
                } else {
                    overtime = outMinute - shiftEndMinute;
                }
            } else {
                ZonedDateTime scheduledEnd = in.toLocalDate()
                        .atTime(shiftEndMinute / 60, shiftEndMinute % 60)
                        .atZone(zoneId);
                overtime = (int) Math.max(0L, Duration.between(scheduledEnd, out).toMinutes());
            }
        } else {
            if (inMinute >= shiftStartMinute) {
                late = Math.max(0, inMinute - lateLimit);
            }
            ZonedDateTime scheduledEnd = in.toLocalDate().plusDays(1)
                    .atTime(shiftEndMinute / 60, shiftEndMinute % 60)
                    .atZone(zoneId);
            if (out.isBefore(scheduledEnd)) {
                early = (int) Duration.between(out, scheduledEnd).toMinutes();
            } else {
                overtime = (int) Duration.between(scheduledEnd, out).toMinutes();
            }
        }
        return new Result(work, late, early, overtime);
    }

    public static String formatMinutes(int minutes) {
        int safe = Math.max(0, minutes);
        return (safe / 60) + "h " + String.format(Locale.US, "%02d", safe % 60) + "m";
    }
}
