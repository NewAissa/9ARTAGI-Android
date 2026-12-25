package com.ftf.artagi.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Small database for the national coach (one row). */
public class CoachDbHelper extends SQLiteOpenHelper {

    private static CoachDbHelper instance;

    public static synchronized CoachDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new CoachDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private CoachDbHelper(Context context) {
        super(context, "9artagi_coach.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE national_coach (id INTEGER PRIMARY KEY, "
                + "name TEXT NOT NULL, photo_path TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }
}