package com.attendrix.app.data.model;

public enum AttendanceStatus {
    PRESENT,
    ABSENT,
    ON_LEAVE,
    HOLIDAY,
    WEEKLY_OFF,
    PUNCHED_IN,
    NOT_PUNCHED;

    public static AttendanceStatus from(String value) {
        if (value == null) {
            return NOT_PUNCHED;
        }
        try {
            return AttendanceStatus.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return NOT_PUNCHED;
        }
    }

    public String label() {
        return switch (this) {
            case PRESENT -> "Present";
            case ABSENT -> "Absent";
            case ON_LEAVE -> "On leave";
            case HOLIDAY -> "Holiday";
            case WEEKLY_OFF -> "Weekly off";
            case PUNCHED_IN -> "Punched in";
            case NOT_PUNCHED -> "Not punched";
        };
    }
}
