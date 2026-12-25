
package com.ftf.artagi.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ftf.artagi.model.Player;
import com.ftf.artagi.model.SquadData;

import java.util.ArrayList;
import java.util.List;

public class SquadDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "9artagi_squad.db";
    private static final int DATABASE_VERSION = 2;

    public SquadDbHelper(Context context) {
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
                "CREATE TABLE players (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "position TEXT NOT NULL," +
                        "shirt_number INTEGER NOT NULL," +
                        "photo_uri TEXT)"
        );

        db.execSQL(
                "CREATE TABLE squads (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "match_id INTEGER," +
                        "formation TEXT NOT NULL," +
                        "created_at INTEGER NOT NULL," +
                        "is_published INTEGER NOT NULL DEFAULT 0)"
        );

        db.execSQL(
                "CREATE TABLE squad_slots (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "squad_id INTEGER NOT NULL," +
                        "slot_index INTEGER NOT NULL," +
                        "role TEXT NOT NULL," +
                        "player_id INTEGER," +
                        "is_substitute INTEGER DEFAULT 0," +
                        "FOREIGN KEY(squad_id) REFERENCES squads(id) " +
                        "ON DELETE CASCADE," +
                        "FOREIGN KEY(player_id) REFERENCES players(id))"
        );

        db.execSQL(
                "CREATE INDEX idx_squads_match " +
                        "ON squads(match_id, is_published)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        if (oldVersion < 2) {

            db.execSQL(
                    "ALTER TABLE squads ADD COLUMN match_id INTEGER"
            );

            db.execSQL(
                    "ALTER TABLE squads ADD COLUMN " +
                            "is_published INTEGER NOT NULL DEFAULT 0"
            );

            db.execSQL(
                    "CREATE INDEX idx_squads_match " +
                            "ON squads(match_id, is_published)"
            );
        }
    }

    // ADD PLAYER

    public long addPlayer(String name, String position,
                          int number, String photoUri) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("position", position);
        values.put("shirt_number", number);
        values.put("photo_uri", photoUri);

        return db.insert("players", null, values);
    }

    // GET ALL PLAYERS

    public List<Player> getAllPlayers() {

        List<Player> players = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT * FROM players ORDER BY name ASC",
                null)) {

            while (c.moveToNext()) {

                players.add(new Player(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("name")),
                        c.getString(c.getColumnIndexOrThrow("position")),
                        c.getInt(c.getColumnIndexOrThrow("shirt_number")),
                        c.getString(c.getColumnIndexOrThrow("photo_uri"))
                ));
            }
        }

        return players;
    }

    // OLD SAVE METHOD - COMPATIBILITY

    public long saveSquad(String formation,
                          long[] playerIds,
                          String[] roles) {

        return saveSquadInternal(
                -1,
                formation,
                playerIds,
                roles
        );
    }

    // SAVE SQUAD FOR A SPECIFIC MATCH

    public long saveSquad(long matchId,
                          String formation,
                          long[] playerIds,
                          String[] roles) {

        if (matchId <= 0 || playerIds == null ||
                roles == null || playerIds.length != roles.length) {
            return -1;
        }

        return saveSquadInternal(
                matchId,
                formation,
                playerIds,
                roles
        );
    }

    private long saveSquadInternal(long matchId,
                                   String formation,
                                   long[] playerIds,
                                   String[] roles) {

        if (formation == null || formation.trim().isEmpty()
                || playerIds == null || roles == null
                || playerIds.length != roles.length) {
            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {

            ContentValues squad = new ContentValues();

            if (matchId > 0) {
                squad.put("match_id", matchId);
            }

            squad.put("formation", formation);
            squad.put("created_at", System.currentTimeMillis());
            squad.put("is_published", 0);

            long squadId = db.insert("squads", null, squad);

            if (squadId == -1) {
                return -1;
            }

            for (int i = 0; i < roles.length; i++) {

                ContentValues slot = new ContentValues();

                slot.put("squad_id", squadId);
                slot.put("slot_index", i);
                slot.put("role", roles[i]);

                if (playerIds[i] > 0) {
                    slot.put("player_id", playerIds[i]);
                }

                slot.put("is_substitute", 0);

                long result = db.insert("squad_slots", null, slot);

                if (result == -1) {
                    return -1;
                }
            }

            db.setTransactionSuccessful();

            return squadId;

        } finally {
            db.endTransaction();
        }
    }

    // PUBLISH / UNPUBLISH SQUAD

    public boolean setSquadPublished(long squadId,
                                     boolean published) {

        ContentValues values = new ContentValues();

        values.put("is_published", published ? 1 : 0);

        return getWritableDatabase().update(
                "squads",
                values,
                "id = ?",
                new String[]{String.valueOf(squadId)}
        ) > 0;
    }

    // GET PUBLISHED SQUAD FOR MATCH

    public SquadData getPublishedSquadForMatch(long matchId) {

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT id, formation FROM squads " +
                        "WHERE match_id = ? AND is_published = 1 " +
                        "ORDER BY created_at DESC LIMIT 1",
                new String[]{String.valueOf(matchId)})) {

            if (!c.moveToFirst()) {
                return null;
            }

            long squadId = c.getLong(0);
            String formation = c.getString(1);

            List<Player> players = new ArrayList<>();
            List<String> roles = new ArrayList<>();

            try (Cursor slots = db.rawQuery(
                    "SELECT ss.role, p.id, p.name, p.position, " +
                            "p.shirt_number, p.photo_uri " +
                            "FROM squad_slots ss " +
                            "LEFT JOIN players p ON ss.player_id = p.id " +
                            "WHERE ss.squad_id = ? " +
                            "AND ss.is_substitute = 0 " +
                            "ORDER BY ss.slot_index ASC",
                    new String[]{String.valueOf(squadId)})) {

                while (slots.moveToNext()) {

                    roles.add(slots.getString(0));

                    if (slots.isNull(1)) {
                        players.add(null);
                    } else {
                        players.add(new Player(
                                slots.getLong(1),
                                slots.getString(2),
                                slots.getString(3),
                                slots.getInt(4),
                                slots.getString(5)
                        ));
                    }
                }
            }

            return new SquadData(
                    squadId,
                    matchId,
                    formation,
                    players,
                    roles
            );
        }
    }

    @Override
    public void close() {
        super.close();
    }
}
