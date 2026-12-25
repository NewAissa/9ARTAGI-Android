package com.ftf.artagi.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.ftf.artagi.model.User;

/** Keeps the logged-in user (id, name, e-mail, role) in SharedPreferences. */
public class SessionManager {

    private static final String PREFS = "artagi_session";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void save(User user) {
        prefs.edit()
                .putLong("id", user.getId())
                .putString("name", user.getFullName())
                .putString("email", user.getEmail())
                .putString("role", user.getRole())
                .apply();
    }

    public boolean isLoggedIn() { return prefs.getLong("id", -1) > 0; }
    public long getUserId() { return prefs.getLong("id", -1); }
    public String getName() { return prefs.getString("name", ""); }
    public String getEmail() { return prefs.getString("email", ""); }
    public String getRole() { return prefs.getString("role", ""); }

    public void logout() { prefs.edit().clear().apply(); }
}
