package com.attendrix.app.data.model;

public enum Role {
    EMPLOYEE,
    HR,
    ADMIN;

    public static Role from(String value) {
        if (value == null) {
            return EMPLOYEE;
        }
        try {
            return Role.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return EMPLOYEE;
        }
    }

    public String label() {
        return switch (this) {
            case HR -> "HR";
            case ADMIN -> "Admin";
            case EMPLOYEE -> "Employee";
        };
    }
}
