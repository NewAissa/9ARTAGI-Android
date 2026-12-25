package com.ftf.artagi.util;

import android.app.Activity;
import android.content.Intent;
import android.widget.ImageView;
import android.widget.TextView;

import com.ftf.artagi.R;
import com.ftf.artagi.util.BottomNavHelper.Tab;
import com.ftf.artagi.view.AdminDashboardActivity;
import com.ftf.artagi.view.MatchManagementActivity;
import com.ftf.artagi.view.MediaNewsManagementActivity;
import com.ftf.artagi.view.SquadManagementActivity;
import com.ftf.artagi.view.SupporterManagementActivity;

/**
 * Admin bottom bar, built on the shared bar:
 * Home | News | (Squad) | Matches | Supporters.
 */
public final class AdminNavHelper {

    private AdminNavHelper() { }

    public static void bind(Activity a, Tab selected) {

        // Re-label the shared bar for the administrator.
        ((ImageView) a.findViewById(R.id.navCalendarIcon))
                .setImageResource(R.drawable.ic_calendar);
        ((TextView) a.findViewById(R.id.navCalendarText))
                .setText(R.string.nav_matches);

        ((ImageView) a.findViewById(R.id.navProfileIcon))
                .setImageResource(R.drawable.ic_squad);
        ((TextView) a.findViewById(R.id.navProfileText))
                .setText(R.string.nav_supporters);

        ImageView center = a.findViewById(R.id.navCenterIcon);
        center.setImageResource(R.drawable.ic_trophy);
        center.setContentDescription(a.getString(R.string.tile_squad));

        BottomNavHelper.bind(a, selected, tab -> open(a, tab));
    }

    private static void open(Activity a, Tab tab) {

        Class<?> target;

        switch (tab) {
            case NEWS:
                target = MediaNewsManagementActivity.class;
                break;
            case TICKETS:        // center button = national squad
                target = SquadManagementActivity.class;
                break;
            case CALENDAR:       // matches
                target = MatchManagementActivity.class;
                break;
            case PROFILE:        // supporters
                target = SupporterManagementActivity.class;
                break;
            default:
                target = AdminDashboardActivity.class;
        }

        if (a.getClass().equals(target)) {
            return;
        }

        Intent intent = new Intent(a, target);

        if (target == AdminDashboardActivity.class) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }

        a.startActivity(intent);
        a.overridePendingTransition(0, 0);
    }
}