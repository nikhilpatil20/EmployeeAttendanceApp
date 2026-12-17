package com.attendrix.app.data.model;

public final class SyncJob {
    public long id;
    public String entityType = "";
    public long entityId;
    public String operation = "";
    public int attempts;
    public String lastError = "";
    public long createdAt;
}
