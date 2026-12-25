package com.ftf.artagi.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import com.ftf.artagi.model.User;
import com.ftf.artagi.view.AdminDashboardActivity;
import com.ftf.artagi.view.HomeActivity;
import com.ftf.artagi.view.SupporterDashboardActivity;

/** Builds explicit intents used for role-based navigation. */
public final class Navigator {

    private Navigator() { }

    /** Dashboard of a role: Administrator -> admin space, others -> supporter space. */
    public static Intent dashboardFor(Context context, String role) {
        Class<?> target = User.ROLE_ADMIN.equals(role)
                ? AdminDashboardActivity.class
                : SupporterDashboardActivity.class;
        return new Intent(context, target);
    }

    /** Clears the session and goes back to the home page (old screens are removed). */
    public static void logoutToHome(Activity activity) {
        new SessionManager(activity).logout();
        Intent i = new Intent(activity, HomeActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(i);
        activity.finish();
    }
}
