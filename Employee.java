package com.attendrix.app.data.model;

public final class Employee {
    public long id;
    public String employeeCode = "";
    public String firebaseUid;
    public String fullName = "";
    public String email = "";
    public String phone = "";
    public String department = "";
    public String designation = "";
    public Role role = Role.EMPLOYEE;
    public EmployeeStatus status = EmployeeStatus.AUTHORIZED;
    public boolean faceRegistered;
    public long shiftId;
    public String joiningDate = "";
    public String deviceHash = "";
    public byte[] passwordSalt;
    public byte[] passwordHash;
    public String photoLocal;
    public String photoUrl;
    public String remoteId;
    public SyncState syncState = SyncState.LOCAL_ONLY;
    public long createdAt;
    public long updatedAt;

    public boolean hasLocalPassword() {
        return passwordHash != null && passwordHash.length > 0;
    }
}
