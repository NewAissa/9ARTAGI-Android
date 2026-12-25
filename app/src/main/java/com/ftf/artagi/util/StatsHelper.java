package com.ftf.artagi.util;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

/** Counts rows across ALL app databases (the app uses more than one .db file). */
public final class StatsHelper {

    private static final String TAG = "9ARTAGI_DB";

    private StatsHelper() { }

    /** Adds up the rows of the table in every database that contains it. */
    public static int countRows(Context context, String... tableCandidates) {

        int total = 0;

        for (String dbName : context.databaseList()) {

            if (!dbName.endsWith(".db")) {
                continue;
            }

            String path = context.getDatabasePath(dbName).getPath();

            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(
                    path, null, SQLiteDatabase.OPEN_READONLY)) {

                for (String table : tableCandidates) {
                    if (tableExists(db, table)) {
                        total += count(db, table);
                        break;
                    }
                }

            } catch (Exception e) {
                Log.w(TAG, "Cannot read " + dbName, e);
            }
        }

        return total;
    }

    /** TEMPORARY: prints every database, table and row count in Logcat. */
    public static void dumpSchema(Context context) {

        for (String dbName : context.databaseList()) {

            if (!dbName.endsWith(".db")) {
                continue;
            }

            String path = context.getDatabasePath(dbName).getPath();

            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(
                    path, null, SQLiteDatabase.OPEN_READONLY);
                 Cursor c = db.rawQuery(
                         "SELECT name FROM sqlite_master WHERE type='table' "
                                 + "AND name NOT LIKE 'sqlite_%' "
                                 + "AND name NOT LIKE 'android_%'", null)) {

                while (c.moveToNext()) {
                    String table = c.getString(0);
                    Log.d(TAG, dbName + "  ->  " + table
                            + " = " + count(db, table));
                }

            } catch (Exception e) {
                Log.w(TAG, "Cannot read " + dbName, e);
            }
        }
    }

    private static boolean tableExists(SQLiteDatabase db, String table) {
        try (Cursor c = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{table})) {
            return c.moveToFirst();
        }
    }

    private static int count(SQLiteDatabase db, String table) {
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + table, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}