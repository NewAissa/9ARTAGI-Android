
package com.ftf.artagi.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ftf.artagi.model.User;
import com.ftf.artagi.util.SecurityUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO: all database access related to users.
 * Includes authentication, registration and supporter administration.
 */
public class UserDao {

    public static final String FILTER_ALL = "ALL";
    public static final String FILTER_ACTIVE = "ACTIVE";
    public static final String FILTER_INACTIVE = "INACTIVE";

    private final DbHelper helper;

    public UserDao(Context context) {
        this.helper = new DbHelper(context);
    }

    // =====================================================
    // 1. REGISTRATION
    // =====================================================

    public long insert(User user, String password) {

        ContentValues v = new ContentValues();

        v.put("full_name", user.getFullName());
        v.put("email", user.getEmail().trim().toLowerCase());
        v.put("phone", user.getPhone());
        v.put("password_hash", SecurityUtil.sha256(password));
        v.put("role", user.getRole());
        v.put("active", user.isActive() ? 1 : 0);

        SQLiteDatabase db = helper.getWritableDatabase();

        return db.insert("users", null, v);
    }

    public boolean emailExists(String email) {

        SQLiteDatabase db = helper.getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT id FROM users WHERE email = ?",
                new String[]{email.trim().toLowerCase()})) {

            return c.moveToFirst();
        }
    }

    // =====================================================
    // 2. AUTHENTICATION
    // =====================================================

    public User authenticate(String email, String password) {

        SQLiteDatabase db = helper.getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT id, full_name, email, phone, role, active " +
                        "FROM users " +
                        "WHERE email = ? AND password_hash = ? AND active = 1",

                new String[]{
                        email.trim().toLowerCase(),
                        SecurityUtil.sha256(password)
                })) {

            if (c.moveToFirst()) {
                return cursorToUser(c);
            }

            return null;
        }
    }

    // =====================================================
    // 3. SUPPORTER DIRECTORY
    // =====================================================

    /**
     * Retrieve supporters with search, filtering and pagination.
     *
     * @param search Search by name, email or phone.
     * @param filter ALL, ACTIVE or INACTIVE.
     * @param limit Number of users per page.
     * @param offset Starting database position.
     */
    public List<User> getSupporters(
            String search,
            String filter,
            int limit,
            int offset) {

        List<User> supporters = new ArrayList<>();

        SQLiteDatabase db = helper.getReadableDatabase();

        StringBuilder sql = new StringBuilder(
                "SELECT id, full_name, email, phone, role, active " +
                        "FROM users WHERE role = ?"
        );

        List<String> args = new ArrayList<>();

        args.add(User.ROLE_SUPPORTER);

        // Search
        if (search != null && !search.trim().isEmpty()) {

            sql.append(
                    " AND (full_name LIKE ? OR email LIKE ? OR phone LIKE ?)"
            );

            String keyword = "%" + search.trim() + "%";

            args.add(keyword);
            args.add(keyword);
            args.add(keyword);
        }

        // Account status filter
        if (FILTER_ACTIVE.equals(filter)) {

            sql.append(" AND active = 1");

        } else if (FILTER_INACTIVE.equals(filter)) {

            sql.append(" AND active = 0");
        }

        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");

        args.add(String.valueOf(Math.max(1, limit)));
        args.add(String.valueOf(Math.max(0, offset)));

        try (Cursor c = db.rawQuery(
                sql.toString(),
                args.toArray(new String[0]))) {

            while (c.moveToNext()) {
                supporters.add(cursorToUser(c));
            }
        }

        return supporters;
    }

    // =====================================================
    // 4. SUPPORTER COUNT
    // =====================================================

    public int getSupporterCount(String filter) {

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";

        List<String> args = new ArrayList<>();
        args.add(User.ROLE_SUPPORTER);

        if (FILTER_ACTIVE.equals(filter)) {

            sql += " AND active = 1";

        } else if (FILTER_INACTIVE.equals(filter)) {

            sql += " AND active = 0";
        }

        try (Cursor c = db.rawQuery(
                sql,
                args.toArray(new String[0]))) {

            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }

        return 0;
    }

    // =====================================================
    // 5. INDIVIDUAL SUPPORTER PROFILE
    // =====================================================

    public User getSupporterById(long userId) {

        SQLiteDatabase db = helper.getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT id, full_name, email, phone, role, active " +
                        "FROM users WHERE id = ? AND role = ?",

                new String[]{
                        String.valueOf(userId),
                        User.ROLE_SUPPORTER
                })) {

            if (c.moveToFirst()) {
                return cursorToUser(c);
            }
        }

        return null;
    }

    // =====================================================
    // 6. ACTIVATE / DEACTIVATE ACCOUNT
    // =====================================================

    public boolean updateSupporterStatus(
            long userId,
            boolean active) {

        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("active", active ? 1 : 0);

        int rows = db.update(
                "users",
                values,
                "id = ? AND role = ?",
                new String[]{
                        String.valueOf(userId),
                        User.ROLE_SUPPORTER
                }
        );

        return rows > 0;
    }

    // =====================================================
    // 7. ROLE MANAGEMENT
    // =====================================================

    /**
     * Supporter management can assign SUPPORTER or MANAGER.
     * It cannot grant ADMIN privileges.
     */
    public boolean updateSupporterRole(
            long userId,
            String newRole) {

        if (!User.ROLE_SUPPORTER.equals(newRole)
                && !User.ROLE_MANAGER.equals(newRole)) {

            return false;
        }

        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("role", newRole);

        int rows = db.update(
                "users",
                values,
                "id = ? AND role = ?",
                new String[]{
                        String.valueOf(userId),
                        User.ROLE_SUPPORTER
                }
        );

        return rows > 0;
    }

    // =====================================================
    // 8. CURSOR MAPPING
    // =====================================================

    private User cursorToUser(Cursor c) {

        User user = new User();

        user.setId(c.getLong(c.getColumnIndexOrThrow("id")));

        user.setFullName(
                c.getString(c.getColumnIndexOrThrow("full_name"))
        );

        user.setEmail(
                c.getString(c.getColumnIndexOrThrow("email"))
        );

        user.setPhone(
                c.getString(c.getColumnIndexOrThrow("phone"))
        );

        user.setRole(
                c.getString(c.getColumnIndexOrThrow("role"))
        );

        user.setActive(
                c.getInt(c.getColumnIndexOrThrow("active")) == 1
        );

        return user;
    }
    public User getUserById(long userId) {

        SQLiteDatabase db = helper.getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT id, full_name, email, phone, role, active FROM users WHERE id = ?",
                new String[]{String.valueOf(userId)})) {

            return c.moveToFirst() ? cursorToUser(c) : null;
        }
    }
}
