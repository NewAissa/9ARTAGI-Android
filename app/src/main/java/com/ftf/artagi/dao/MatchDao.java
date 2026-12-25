
package com.ftf.artagi.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ftf.artagi.model.Match;

import java.util.ArrayList;
import java.util.List;

public class MatchDao {

    private static final String TABLE = "matches";

    private static final String COLS =
            "id, competition, home_team, away_team, match_date, venue, " +
                    "match_type, home_score, away_score, status, published";

    private final DbHelper helper;

    public MatchDao(Context context) {
        helper = DbHelper.getInstance(context);
    }

    // CREATE: Insert a new match
    public long insert(Match match) {
        SQLiteDatabase db = helper.getWritableDatabase();

        return db.insert(TABLE, null, toContentValues(match));
    }

    // READ: Retrieve a match by ID
    public Match getById(long id) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT " + COLS + " FROM " + TABLE + " WHERE id = ?",
                new String[]{String.valueOf(id)})) {

            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    // READ: Retrieve matches with optional filters
    public List<Match> getAll(
            String statusFilter,
            boolean includeUnpublished) {

        StringBuilder sql = new StringBuilder(
                "SELECT " + COLS + " FROM " + TABLE + " WHERE 1=1"
        );

        List<String> args = new ArrayList<>();

        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" AND status = ?");
            args.add(statusFilter);
        }

        if (!includeUnpublished) {
            sql.append(" AND published = 1");
        }

        if (Match.STATUS_SCHEDULED.equals(statusFilter)) {
            sql.append(" ORDER BY match_date ASC");
        } else {
            sql.append(" ORDER BY match_date DESC");
        }

        List<Match> matches = new ArrayList<>();

        try (Cursor c = helper.getReadableDatabase().rawQuery(
                sql.toString(),
                args.toArray(new String[0]))) {

            while (c.moveToNext()) {
                matches.add(fromCursor(c));
            }
        }

        return matches;
    }

    // UPDATE: Edit an existing match
    public int update(Match match) {
        SQLiteDatabase db = helper.getWritableDatabase();

        return db.update(
                TABLE,
                toContentValues(match),
                "id = ?",
                new String[]{String.valueOf(match.getId())}
        );
    }

    // UPDATE: Publish or unpublish a match
    public int setPublished(long id, boolean published) {
        ContentValues values = new ContentValues();
        values.put("published", published ? 1 : 0);

        return helper.getWritableDatabase().update(
                TABLE,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // DELETE: Delete a match by ID
    public int delete(long id) {
        return helper.getWritableDatabase().delete(
                TABLE,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Convert Match object into SQLite values
    private ContentValues toContentValues(Match match) {
        ContentValues values = new ContentValues();

        values.put("competition", match.getCompetition());
        values.put("home_team", match.getHomeTeam());
        values.put("away_team", match.getAwayTeam());
        values.put("match_date", match.getDateTime());
        values.put("venue", match.getVenue());
        values.put("match_type", match.getType());
        values.put("status", match.getStatus());
        values.put("published", match.isPublished() ? 1 : 0);

        if (match.getHomeScore() == null) {
            values.putNull("home_score");
        } else {
            values.put("home_score", match.getHomeScore());
        }

        if (match.getAwayScore() == null) {
            values.putNull("away_score");
        } else {
            values.put("away_score", match.getAwayScore());
        }

        return values;
    }

    // Convert SQLite row into Match object
    private Match fromCursor(Cursor c) {
        Match match = new Match();

        match.setId(c.getLong(0));
        match.setCompetition(c.getString(1));
        match.setHomeTeam(c.getString(2));
        match.setAwayTeam(c.getString(3));
        match.setDateTime(c.getString(4));
        match.setVenue(c.getString(5));
        match.setType(c.getString(6));

        match.setHomeScore(c.isNull(7) ? null : c.getInt(7));
        match.setAwayScore(c.isNull(8) ? null : c.getInt(8));

        match.setStatus(c.getString(9));
        match.setPublished(c.getInt(10) == 1);

        return match;
    }
}
