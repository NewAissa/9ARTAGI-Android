
package com.ftf.artagi.model;

public class NewsMedia {

    private long id;
    private long postId;
    private String uri;
    private String mimeType;
    private String displayName;
    private long durationSeconds;
    private int sortOrder;

    public NewsMedia(long id, long postId, String uri,
                     String mimeType, String displayName,
                     long durationSeconds, int sortOrder) {

        this.id = id;
        this.postId = postId;
        this.uri = uri;
        this.mimeType = mimeType;
        this.displayName = displayName;
        this.durationSeconds = durationSeconds;
        this.sortOrder = sortOrder;
    }

    public long getId() {
        return id;
    }

    public long getPostId() {
        return postId;
    }

    public String getUri() {
        return uri;
    }

    public String getMimeType() {
        return mimeType;
    }

    public String getDisplayName() {
        return displayName;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
