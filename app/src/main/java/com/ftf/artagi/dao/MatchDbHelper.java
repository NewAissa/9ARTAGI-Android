
package com.ftf.artagi.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ftf.artagi.model.Match;

import java.util.ArrayList;
import java.util.List;

public class MatchDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "9artagi_matches.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_MATCHES = "matches";

    private static final String COL_ID = "id";
    private static final String COL_HOME = "home_team";
    private static final String COL_OPPONENT = "opponent";
    private static final String COL_COMPETITION = "competition";
    private static final String COL_STADIUM = "stadium";
    private static final String COL_DATE = "match_date";
    private static final String COL_STATUS = "status";
    private static final String COL_HOME_SCORE = "home_score";
    private static final String COL_AWAY_SCORE = "away_score";

    public MatchDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE " + TABLE_MATCHES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_HOME + " TEXT NOT NULL, " +
                COL_OPPONENT + " TEXT NOT NULL, " +
                COL_COMPETITION + " TEXT NOT NULL, " +
                COL_STADIUM + " TEXT NOT NULL, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_STATUS + " TEXT NOT NULL, " +
                COL_HOME_SCORE + " INTEGER, " +
                COL_AWAY_SCORE + " INTEGER" +
                ")";

        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {

        // Future database migrations will be implemented here.
    }

    public long insertMatch(Match match) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = toContentValues(match);

        return db.insert(TABLE_MATCHES, null, values);
    }

    public int updateMatch(Match match) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = toContentValues(match);

        return db.update(
                TABLE_MATCHES,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(match.getId())}
        );
    }

    public int deleteMatch(long id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_MATCHES,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public List<Match> getAllMatches() {

        List<Match> matches = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_MATCHES,
                null,
                null,
                null,
                null,
                null,
                COL_DATE + " ASC, " + COL_ID + " DESC"
        )) {

            while (cursor.moveToNext()) {

                Integer homeScore = cursor.isNull(
                        cursor.getColumnIndexOrThrow(COL_HOME_SCORE))
                        ? null
                        : cursor.getInt(cursor.getColumnIndexOrThrow(COL_HOME_SCORE));

                Integer awayScore = cursor.isNull(
                        cursor.getColumnIndexOrThrow(COL_AWAY_SCORE))
                        ? null
                        : cursor.getInt(cursor.getColumnIndexOrThrow(COL_AWAY_SCORE));

                Match match = new Match();

                match.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));

                match.setHomeTeam(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_HOME))
                );

                match.setOpponent(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OPPONENT))
                );

                match.setCompetition(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPETITION))
                );

                match.setStadium(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_STADIUM))
                );

                match.setMatchDate(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
                );

                match.setStatus(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
                );

                match.setHomeScore(homeScore);
                match.setAwayScore(awayScore);

                matches.add(match);

            }
        }

        return matches;
    }

    public int countByStatus(String status) {

        SQLiteDatabase db = getReadableDatabase();

        int count = 0;

        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_MATCHES +
                        " WHERE " + COL_STATUS + " = ?",
                new String[]{status}
        )) {

            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        }

        return count;
    }

    public int countAll() {

        SQLiteDatabase db = getReadableDatabase();

        int count = 0;

        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_MATCHES,
                null
        )) {

            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        }

        return count;
    }

    private ContentValues toContentValues(Match match) {

        ContentValues values = new ContentValues();

        values.put(COL_HOME, match.getHomeTeam());
        values.put(COL_OPPONENT, match.getOpponent());
        values.put(COL_COMPETITION, match.getCompetition());
        values.put(COL_STADIUM, match.getStadium());
        values.put(COL_DATE, match.getMatchDate());
        values.put(COL_STATUS, match.getStatus());

        if (match.getHomeScore() == null) {
            values.putNull(COL_HOME_SCORE);
        } else {
            values.put(COL_HOME_SCORE, match.getHomeScore());
        }

        if (match.getAwayScore() == null) {
            values.putNull(COL_AWAY_SCORE);
        } else {
            values.put(COL_AWAY_SCORE, match.getAwayScore());
        }

        return values;
    }
}
