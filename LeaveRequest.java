package com.attendrix.app.data.model;

public final class LeaveRequest {
    public long id;
    public String remoteId;
    public String employeeCode = "";
    public String employeeName = "";
    public LeaveType type = LeaveType.CL;
    public String startDate = "";
    public String endDate = "";
    public double days;
    public boolean halfDay;
    public String reason = "";
    public LeaveStatus status = LeaveStatus.PENDING;
    public String reviewerCode = "";
    public String reviewNote = "";
    public long createdAt;
    public long updatedAt;
    public SyncState syncState = SyncState.PENDING;
}
