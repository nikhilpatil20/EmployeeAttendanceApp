package com.attendrix.app.data.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MonthSnapshot {
    public int year;
    public int month;
    public int presentDays;
    public int absentDays;
    public int leaveDays;
    public int holidayDays;
    public int weeklyOffDays;
    public int totalWorkMinutes;
    public int totalLateMinutes;
    public int totalEarlyMinutes;
    public int totalOvertimeMinutes;
    public final Map<String, DayCell> days = new LinkedHashMap<>();
    public final List<AttendanceRecord> records = new ArrayList<>();
}
