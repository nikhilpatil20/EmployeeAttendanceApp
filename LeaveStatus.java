package com.attendrix.app.data.model;

public enum LeaveStatus {
    PENDING,
    APPROVED,
    REJECTED,
    CANCELLED,
    REVOKED;

    public static LeaveStatus from(String value) {
        if (value == null) {
            return PENDING;
        }
        try {
            return LeaveStatus.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return PENDING;
        }
    }
}
