package com.ftf.artagi.util;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.ftf.artagi.R;

/**
 * Shared bottom navigation (Home, News, Tickets, Calendar, Profile).
 * Used by the visitor zone now and by the supporter zone later.
 */
public final class BottomNavHelper {

    public enum Tab { HOME, NEWS, TICKETS, CALENDAR, PROFILE }

    public interface OnTabClick {
        void onTab(Tab tab);
    }

    private BottomNavHelper() { }

    public static void bind(Activity a, Tab selected, OnTabClick listener) {

        int red = ContextCompat.getColor(a, R.color.red);
        int muted = ContextCompat.getColor(a, R.color.ink_60);

        style(a, R.id.navHomeIcon, R.id.navHomeText, selected == Tab.HOME, red, muted);
        style(a, R.id.navNewsIcon, R.id.navNewsText, selected == Tab.NEWS, red, muted);
        style(a, R.id.navCalendarIcon, R.id.navCalendarText, selected == Tab.CALENDAR, red, muted);
        style(a, R.id.navProfileIcon, R.id.navProfileText, selected == Tab.PROFILE, red, muted);

        click(a, R.id.navHome, Tab.HOME, listener);
        click(a, R.id.navNews, Tab.NEWS, listener);
        click(a, R.id.navTickets, Tab.TICKETS, listener);
        click(a, R.id.navCalendar, Tab.CALENDAR, listener);
        click(a, R.id.navProfile, Tab.PROFILE, listener);
    }

    private static void click(Activity a, int viewId, Tab tab, OnTabClick l) {
        View v = a.findViewById(viewId);
        if (v != null) {
            v.setOnClickListener(x -> l.onTab(tab));
        }
    }

    private static void style(Activity a, int iconId, int textId,
                              boolean active, int red, int muted) {
        ImageView icon = a.findViewById(iconId);
        TextView text = a.findViewById(textId);
        int color = active ? red : muted;

        ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(color));
        text.setTextColor(color);
        text.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
    }
}
