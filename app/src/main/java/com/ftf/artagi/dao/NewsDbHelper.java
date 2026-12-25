
package com.ftf.artagi.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ftf.artagi.model.NewsPost;
import com.ftf.artagi.model.NewsMedia;

import java.util.ArrayList;
import java.util.List;

public class NewsDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "9artagi_news.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_POSTS = "news_posts";
    private static final String TABLE_MEDIA = "news_media";

    public NewsDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE " + TABLE_POSTS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "title TEXT NOT NULL, " +
                        "content TEXT NOT NULL, " +
                        "status TEXT NOT NULL DEFAULT 'Draft', " +
                        "created_at INTEGER NOT NULL, " +
                        "updated_at INTEGER NOT NULL)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_MEDIA + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "post_id INTEGER NOT NULL, " +
                        "uri TEXT NOT NULL, " +
                        "mime_type TEXT, " +
                        "display_name TEXT, " +
                        "duration_seconds INTEGER DEFAULT 0, " +
                        "sort_order INTEGER DEFAULT 0, " +
                        "FOREIGN KEY(post_id) REFERENCES " +
                        TABLE_POSTS + "(id) ON DELETE CASCADE)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        // Preserve existing publications during future upgrades.
    }

    // CREATE PUBLICATION
    public long insertPost(String title, String content, String status) {

        SQLiteDatabase db = getWritableDatabase();

        long now = System.currentTimeMillis();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("content", content);
        values.put("status", status);
        values.put("created_at", now);
        values.put("updated_at", now);

        return db.insert(TABLE_POSTS, null, values);
    }

    // UPDATE PUBLICATION
    public int updatePost(long id, String title,
                          String content, String status) {

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("content", content);
        values.put("status", status);
        values.put("updated_at", System.currentTimeMillis());

        return getWritableDatabase().update(
                TABLE_POSTS,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // UPDATE PUBLICATION STATUS
    public int updateStatus(long id, String status) {

        ContentValues values = new ContentValues();

        values.put("status", status);
        values.put("updated_at", System.currentTimeMillis());

        return getWritableDatabase().update(
                TABLE_POSTS,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // DELETE PUBLICATION AND ITS MEDIA RECORDS
    public int deletePost(long id) {

        return getWritableDatabase().delete(
                TABLE_POSTS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // GET ALL PUBLICATIONS
    public List<NewsPost> getAllPosts() {

        List<NewsPost> posts = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_POSTS,
                null,
                null,
                null,
                null,
                null,
                "updated_at DESC"
        )) {

            while (cursor.moveToNext()) {

                posts.add(new NewsPost(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("content")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"))
                ));
            }
        }

        return posts;
    }

    // ATTACH MEDIA TO A PUBLICATION
    public long insertMedia(long postId, String uri,
                            String mimeType, String displayName,
                            long durationSeconds, int sortOrder) {

        ContentValues values = new ContentValues();

        values.put("post_id", postId);
        values.put("uri", uri);
        values.put("mime_type", mimeType);
        values.put("display_name", displayName);
        values.put("duration_seconds", durationSeconds);
        values.put("sort_order", sortOrder);

        return getWritableDatabase().insert(
                TABLE_MEDIA, null, values
        );
    }

    // GET MEDIA ATTACHED TO A PUBLICATION
    public List<NewsMedia> getMediaForPost(long postId) {

        List<NewsMedia> mediaList = new ArrayList<>();

        try (Cursor cursor = getReadableDatabase().query(
                TABLE_MEDIA,
                null,
                "post_id = ?",
                new String[]{String.valueOf(postId)},
                null,
                null,
                "sort_order ASC, id ASC"
        )) {

            while (cursor.moveToNext()) {

                mediaList.add(new NewsMedia(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("post_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("uri")),
                        cursor.getString(cursor.getColumnIndexOrThrow("mime_type")),
                        cursor.getString(cursor.getColumnIndexOrThrow("display_name")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("duration_seconds")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("sort_order"))
                ));
            }
        }

        return mediaList;
    }

    // DELETE ONE ATTACHMENT
    public int deleteMedia(long mediaId) {

        return getWritableDatabase().delete(
                TABLE_MEDIA,
                "id = ?",
                new String[]{String.valueOf(mediaId)}
        );
    }
}
