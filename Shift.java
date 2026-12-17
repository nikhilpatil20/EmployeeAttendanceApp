package com.attendrix.app.data.model;

public final class Shift {
    public long id;
    public String name = "";
    public int startMinute;
    public int endMinute;
    public int graceMinutes;
    public int weeklyOffMask;
    public SyncState syncState = SyncState.PENDING;
}
