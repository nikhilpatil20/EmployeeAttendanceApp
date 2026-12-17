package com.attendrix.app.data.model;

public final class LeaveBalance {
    public long id;
    public String employeeCode = "";
    public LeaveType type = LeaveType.CL;
    public int year;
    public double allocated;
    public double used;
    public SyncState syncState = SyncState.PENDING;

    public double remaining() {
        if (type == LeaveType.LOP) {
            return 0d;
        }
        return Math.max(0d, allocated - used);
    }
}
