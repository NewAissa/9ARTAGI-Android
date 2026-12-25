package com.ftf.artagi.model;

import java.util.ArrayList;
import java.util.List;

/** Model: one article of the news feed with its media attachments. */
public class NewsFeedItem {

    /** A photo, a video or a file attached to an article. */
    public static class Attachment {
        public static final int IMAGE = 0;
        public static final int VIDEO = 1;
        public static final int FILE = 2;

        public final int type;
        /** Content URI, file:// URI or absolute file path. */
        public final String uri;
        public final String name;

        public Attachment(int type, String uri, String name) {
            this.type = type;
            this.uri = uri;
            this.name = name;
        }
    }

    private long id;
    private String title;
    private String summary;
    private String content;
    private String category;
    private long publishedAt;

    private final List<Attachment> attachments = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCategory() { return category == null ? "" : category; }
    public void setCategory(String category) { this.category = category; }
    public long getPublishedAt() { return publishedAt; }
    public void setPublishedAt(long publishedAt) { this.publishedAt = publishedAt; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<Attachment> getAttachments() { return attachments; }
    public void addAttachment(Attachment a) { attachments.add(a); }

    /** Short text for the list: the summary, or the beginning of the content. */
    public String getSummary() {
        if (summary != null && !summary.trim().isEmpty()) return summary;
        if (content == null) return "";
        String c = content.trim();
        return c.length() > 110 ? c.substring(0, 110) + "…" : c;
    }

    public List<Attachment> byType(int type) {
        List<Attachment> out = new ArrayList<>();
        for (Attachment a : attachments) {
            if (a.type == type) out.add(a);
        }
        return out;
    }


    public int count(int type) { return byType(type).size(); }

    /** First photo, otherwise the first video (its frame is used as cover). */
    public String getCoverUri() {
        List<Attachment> images = byType(Attachment.IMAGE);
        if (!images.isEmpty()) return images.get(0).uri;
        List<Attachment> videos = byType(Attachment.VIDEO);
        return videos.isEmpty() ? null : videos.get(0).uri;
    }

    public boolean isCoverVideo() {
        return count(Attachment.IMAGE) == 0 && count(Attachment.VIDEO) > 0;
    }

    /** FOOTBALL_NEWS -> "Football news". */
    public static String prettyCategory(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        String s = raw.trim().replace('_', ' ').toLowerCase();
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}