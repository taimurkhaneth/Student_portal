package com.szabist.studentcard;

/**
 * Model representing a locally stored student note/task with cloud sync state.
 */
public class StudentNote {

    public static final String STATUS_SYNCED = "SYNCED";
    public static final String STATUS_PENDING_CREATE = "PENDING_CREATE";
    public static final String STATUS_PENDING_UPDATE = "PENDING_UPDATE";
    public static final String STATUS_PENDING_DELETE = "PENDING_DELETE";

    private long id;
    private long remoteId;
    private String title;
    private String content;
    private String syncStatus;
    private String updatedAt;

    public StudentNote(long id, long remoteId, String title, String content,
                       String syncStatus, String updatedAt) {
        this.id = id;
        this.remoteId = remoteId;
        this.title = title;
        this.content = content;
        this.syncStatus = syncStatus;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public long getRemoteId() {
        return remoteId;
    }

    public void setRemoteId(long remoteId) {
        this.remoteId = remoteId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
