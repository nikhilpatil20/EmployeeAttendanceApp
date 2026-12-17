package com.attendrix.app.data.model;

public final class WeekSnapshot {
    public final String[] labels = new String[7];
    public final int[] workMinutes = new int[7];
    public int totalWorkMinutes;
    public int totalLateMinutes;
    public int totalOvertimeMinutes;
    public int totalEarlyMinutes;
    public String rangeLabel = "";
}
