package com.ftf.artagi.dao;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.ftf.artagi.util.DateUtil;

import java.util.Calendar;

/** Demo data inserted at the first launch (dates are relative to today). */
final class SeedData {

    private SeedData() { }

    static void insert(SQLiteDatabase db) {
        match(db, "Friendly", "Tunisia", "Egypt", 9, 20, "Stade Olympique de Radès", "FRIENDLY", null, null, "SCHEDULED", 1);
        match(db, "Qualifiers", "Tunisia", "Morocco", 23, 18, "Stade Olympique de Radès", "OFFICIAL", null, null, "SCHEDULED", 1);
        match(db, "Qualifiers", "Tunisia", "Algeria", -12, 20, "Stade Olympique de Radès", "OFFICIAL", 2, 1, "PLAYED", 1);
        match(db, "Friendly", "Senegal", "Tunisia", -30, 19, "Stade de Dakar", "FRIENDLY", 0, 0, "PLAYED", 1);
        match(db, "Qualifiers", "Tunisia", "Mali", -45, 18, "Stade Olympique de Radès", "OFFICIAL", 3, 1, "PLAYED", 1);
        match(db, "Friendly", "Tunisia", "Ghana", 40, 20, "Stade Olympique de Radès", "FRIENDLY", null, null, "SCHEDULED", 0);

        news(db, "Welcome to the 9ARTAGI app", "The Tunisian Football Federation application brings the match schedule, the latest news and the national squad to your phone.", "FEDERATION", 0);
        news(db, "Training camp preparations begin", "The technical staff starts the preparation of the next international window. The list of players will be announced by the Head Coach.", "NATIONAL_TEAM", 2);
        news(db, "Match schedule updated", "New matches were added to the calendar. Check the Matches section for dates, venues and kick-off times.", "COMPETITIONS", 5);

        player(db, "Karim Ben Youssef", "GK", "Demo Club A", 1, 24, 0, 1);
        player(db, "Anis Jebali", "GK", "Demo Club B", 16, 6, 0, 1);
        player(db, "Mohamed Trabelsi", "DEF", "Demo Club C", 2, 31, 1, 1);
        player(db, "Walid Hamdi", "DEF", "Demo Club D", 3, 18, 0, 1);
        player(db, "Sami Khelifi", "DEF", "Demo Club A", 4, 40, 3, 1);
        player(db, "Rami Cherif", "DEF", "Demo Club E", 5, 12, 0, 1);

        player(db, "Hatem Gharbi", "DEF", "Demo Club F", 15, 3, 0, 0);
        player(db, "Yassine Mansouri", "MID", "Demo Club B", 6, 35, 4, 1);
        player(db, "Omar Slimani", "MID", "Demo Club G", 8, 22, 5, 1);
        player(db, "Fares Bouazizi", "MID", "Demo Club C", 10, 47, 12, 1);
        player(db, "Nizar Dridi", "MID", "Demo Club D", 14, 9, 1, 0);
        player(db, "Amine Chaabane", "FWD", "Demo Club H", 9, 38, 17, 1);
        player(db, "Bilel Sassi", "FWD", "Demo Club E", 11, 15, 6, 1);
        player(db, "Zied Meddeb", "FWD", "Demo Club A", 7, 27, 9, 1);
    }

    private static String stamp(int days, int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return DateUtil.build(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH), hour, minute);
    }

    private static void match(SQLiteDatabase db, String competition, String home, String away, int days, int hour,
                              String venue, String type, Integer hs, Integer as, String status, int published) {
        ContentValues v = new ContentValues();
        v.put("competition", competition);
        v.put("home_team", home);
        v.put("away_team", away);
        v.put("match_date", stamp(days, hour, 0));
        v.put("venue", venue);
        v.put("match_type", type);
        if (hs == null) v.putNull("home_score"); else v.put("home_score", hs);
        if (as == null) v.putNull("away_score"); else v.put("away_score", as);
        v.put("status", status);
        v.put("published", published);
        db.insert("matches", null, v);
    }


    private static void news(SQLiteDatabase db, String title, String content, String category, int daysAgo) {
        ContentValues v = new ContentValues();
        v.put("title", title);
        v.put("content", content);
        v.put("category", category);
        v.put("author_id", 1);
        v.put("status", "PUBLISHED");
        v.put("published_at", stamp(-daysAgo, 10, 0));
        db.insert("news", null, v);
    }

    private static void player(SQLiteDatabase db, String name, String pos, String club, int number,
                               int caps, int goals, int inSquad) {
        ContentValues v = new ContentValues();
        v.put("full_name", name);
        v.put("position", pos);
        v.put("club", club);
        v.put("shirt_number", number);
        v.put("caps", caps);
        v.put("goals", goals);
        v.put("in_squad", inSquad);
        v.put("active", 1);
        db.insert("players", null, v);
    }
}