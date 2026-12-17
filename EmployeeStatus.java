package com.attendrix.app.data.model;

public enum EmployeeStatus {
    AUTHORIZED,
    PENDING_EMAIL,
    ACTIVE,
    SUSPENDED;

    public static EmployeeStatus from(String value) {
        if (value == null) {
            return AUTHORIZED;
        }
        try {
            return EmployeeStatus.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return AUTHORIZED;
        }
    }
}
