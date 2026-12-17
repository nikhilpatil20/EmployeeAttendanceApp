package com.attendrix.app.data.model;

public final class Holiday {
    public long id;
    public String date = "";
    public String name = "";
    public SyncState syncState = SyncState.PENDING;
}
