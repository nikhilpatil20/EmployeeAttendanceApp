package com.attendrix.app.data.model;

public enum SyncState {
    PENDING,
    SYNCED,
    LOCAL_ONLY,
    FAILED;

    public static SyncState from(String value) {
        if (value == null) {
            return LOCAL_ONLY;
        }
        try {
            return SyncState.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return LOCAL_ONLY;
        }
    }
}
