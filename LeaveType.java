package com.attendrix.app.data.model;

public enum LeaveType {
    CL("Casual leave"),
    SL("Sick leave"),
    PL("Privilege leave"),
    LOP("Leave without pay");

    public final String label;

    LeaveType(String label) {
        this.label = label;
    }

    public static LeaveType from(String value) {
        if (value == null) {
            return CL;
        }
        try {
            return LeaveType.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return CL;
        }
    }
}
