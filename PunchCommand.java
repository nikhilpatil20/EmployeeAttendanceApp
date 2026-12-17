package com.attendrix.app.data.model;

public final class PunchCommand {
    public String employeeCode;
    public double latitude;
    public double longitude;
    public float accuracyMeters;
    public boolean mockLocation;
    public long locationTimeMillis;
    public long deviceTimeMillis;
    public float faceScore;
    public boolean faceVerified;
}
