package com.attendrix.app.core;

public final class Constants {
    public static final String FIREBASE_PLACEHOLDER_PROJECT = "attendrix-placeholder";
    public static final float FACE_MATCH_THRESHOLD = 0.92f;
    public static final int FACE_SAMPLE_TARGET = 4;
    public static final float MAX_EULER_DEGREES = 12f;
    public static final float BLINK_CLOSED = 0.35f;
    public static final float BLINK_OPEN = 0.75f;
    public static final float MIN_FACE_WIDTH_RATIO = 0.28f;
    public static final float MAX_LOCATION_ACCURACY_METERS = 120f;
    public static final long MAX_TIME_SKEW_MS = 5L * 60L * 1000L;
    public static final long OPEN_PUNCH_WINDOW_MS = 18L * 60L * 60L * 1000L;
    public static final int LOGIN_MAX_ATTEMPTS = 5;
    public static final long LOGIN_LOCK_MS = 60_000L;
    public static final double DEFAULT_GEOFENCE_RADIUS_METERS = 150d;
    public static final double CL_ALLOCATION = 8d;
    public static final double SL_ALLOCATION = 8d;
    public static final double PL_ALLOCATION = 12d;
    public static final int DEFAULT_SHIFT_START = 9 * 60 + 30;
    public static final int DEFAULT_SHIFT_END = 18 * 60 + 30;
    public static final int DEFAULT_GRACE_MINUTES = 10;
    public static final int DEFAULT_WEEKLY_OFF_MASK = (1 << 0) | (1 << 6);
    public static final long APP_LOCK_TIMEOUT_MS = 2L * 60L * 1000L;
    public static final String ERP_ATTENDANCE_PATH = "/api/v1/attendance";
    public static final String ERP_LEAVE_PATH = "/api/v1/leaves";
    public static final String ERP_EMPLOYEES_PATH = "/api/v1/employees";
    public static final String ERP_HEALTH_PATH = "/api/v1/health";
    public static final int DB_VERSION = 1;
    public static final String DB_NAME = "attendrix.db";

    private Constants() {
    }
}
