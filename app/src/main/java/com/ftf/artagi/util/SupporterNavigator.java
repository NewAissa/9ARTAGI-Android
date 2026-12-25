
package com.ftf.artagi.util;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.ftf.artagi.R;
import com.ftf.artagi.util.BottomNavHelper.Tab;
import com.ftf.artagi.view.MatchesActivity;
import com.ftf.artagi.view.MyProfileActivity;
import com.ftf.artagi.view.NewsFeedActivity;
import com.ftf.artagi.view.SupporterHomeActivity;
import com.ftf.artagi.view.SupporterNationalSquadActivity;

/**
 * Navigation used by the supporter zone.
 */
public final class SupporterNavigator {

    private SupporterNavigator() {
    }

    public static void open(Activity a, Tab tab) {

        Class<?> destination;

        switch (tab) {

            case HOME:
                destination = SupporterHomeActivity.class;
                break;

            case NEWS:
                destination = NewsFeedActivity.class;
                break;

            case CALENDAR:
                destination = MatchesActivity.class;
                break;

            case PROFILE:
                destination = MyProfileActivity.class;
                break;

            case TICKETS:
                comingSoon(a);
                return;

            default:
                comingSoon(a);
                return;
        }

        // Avoid reopening the current screen.
        if (destination.isInstance(a)) {
            return;
        }

        Intent intent = new Intent(a, destination);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        a.startActivity(intent);
        a.overridePendingTransition(0, 0);
    }

    public static void comingSoon(Activity a) {
        Toast.makeText(
                a,
                R.string.coming_soon,
                Toast.LENGTH_SHORT
        ).show();
    }

    public static String initials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "?";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (
                parts[0].substring(0, 1)
                        + parts[parts.length - 1].substring(0, 1)
        ).toUpperCase();
    }
}
