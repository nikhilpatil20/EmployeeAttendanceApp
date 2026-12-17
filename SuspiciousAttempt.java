package com.attendrix.app.data.model;

public final class SuspiciousAttempt {
    public long id;
    public String remoteId;
    public String employeeCode = "";
    public long attemptedAt;
    public double latitude;
    public double longitude;
    public String reason = "";
    public SyncState syncState = SyncState.PENDING;
}
