package com.attendrix.app.data.model;

public final class AttendanceRecord {
    public long id;
    public String remoteId;
    public String employeeCode = "";
    public String employeeName = "";
    public String workDate = "";
    public long punchInAt;
    public long punchOutAt;
    public double inLatitude;
    public double inLongitude;
    public double outLatitude;
    public double outLongitude;
    public float inAccuracy;
    public float outAccuracy;
    public boolean inVerified;
    public boolean outVerified;
    public boolean inMock;
    public boolean outMock;
    public float inFaceScore;
    public float outFaceScore;
    public AttendanceStatus status = AttendanceStatus.NOT_PUNCHED;
    public int lateMinutes;
    public int earlyMinutes;
    public int breakMinutes;
    public int workMinutes;
    public int overtimeMinutes;
    public String zoneId = "";
    public SyncState syncState = SyncState.PENDING;
    public long createdAt;
    public long updatedAt;

    public boolean isOpen() {
        return punchInAt > 0L && punchOutAt <= 0L;
    }
}
