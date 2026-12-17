package com.attendrix.app.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class DateTimes {
    public static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);
    public static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);

    private DateTimes() {
    }

    public static ZoneId zone(String id) {
        if (id == null || id.isBlank()) {
            return ZoneId.systemDefault();
        }
        try {
            return ZoneId.of(id);
        } catch (DateTimeParseException | java.time.DateTimeException exception) {
            return ZoneId.systemDefault();
        }
    }

    public static String today(ZoneId zoneId) {
        return LocalDate.now(zoneId).format(ISO);
    }

    public static LocalDate parse(String iso) {
        return LocalDate.parse(iso, ISO);
    }

    public static String formatDisplay(String iso) {
        try {
            return parse(iso).format(DISPLAY);
        } catch (RuntimeException exception) {
            return iso;
        }
    }

    public static String formatTime(long millis, ZoneId zoneId) {
        if (millis <= 0L) {
            return "--";
        }
        return Instant.ofEpochMilli(millis).atZone(zoneId).format(TIME);
    }

    public static String formatDateTime(long millis, ZoneId zoneId) {
        if (millis <= 0L) {
            return "--";
        }
        return Instant.ofEpochMilli(millis).atZone(zoneId).format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.US));
    }

    public static String fromMinutes(int minutes) {
        int normalized = Math.floorMod(minutes, 24 * 60);
        return String.format(Locale.US, "%02d:%02d", normalized / 60, normalized % 60);
    }

    public static YearMonth monthOf(String iso) {
        return YearMonth.from(parse(iso));
    }
}
