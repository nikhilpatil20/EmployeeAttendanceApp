package com.attendrix.app.data.model;

public final class BreakSpan {
    public long id;
    public long attendanceId;
    public long startAt;
    public long endAt;
    public SyncState syncState = SyncState.PENDING;
}
