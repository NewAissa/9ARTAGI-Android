package com.ftf.artagi.util;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.ftf.artagi.R;
import com.ftf.artagi.model.Match;

/** Display helpers shared by the match list and the match detail. */
public final class MatchUi {

    private MatchUi() { }

    public static boolean isTunisia(String team) {
        return team != null && (team.equalsIgnoreCase("Tunisia") || team.equalsIgnoreCase("Tunisie")
                || team.equals("تونس"));
    }

    /** Tunisia shows the FTF logo; other teams show a round badge with 3 letters. */
    public static void bindTeam(TextView initials, ImageView logo, String team) {
        boolean tunisia = isTunisia(team);
        logo.setVisibility(tunisia ? View.VISIBLE : View.GONE);
        initials.setVisibility(tunisia ? View.GONE : View.VISIBLE);
        if (!tunisia) {
            String t = team == null ? "" : team.trim();
            initials.setText((t.length() > 3 ? t.substring(0, 3) : t).toUpperCase());
        }
    }


    public static String statusLabel(Context c, Match m) {
        if (m.isPlayed()) return c.getString(R.string.mx_status_played);
        if (m.isScheduled()) return c.getString(R.string.mx_status_scheduled);
        return c.getString(R.string.mx_status_postponed);
    }

    public static void bindStatus(Context c, TextView chip, Match m) {
        chip.setText(statusLabel(c, m));
        if (m.isPlayed()) {
            chip.setBackgroundResource(R.drawable.bg_banner_black);
            chip.setTextColor(ContextCompat.getColor(c, R.color.cream));
        } else if (m.isScheduled()) {
            chip.setBackgroundResource(R.drawable.bg_btn_red);
            chip.setTextColor(ContextCompat.getColor(c, R.color.white));
        } else {
            chip.setBackgroundResource(R.drawable.bg_btn_cream);
            chip.setTextColor(ContextCompat.getColor(c, R.color.red_dark));
        }
    }

    public static String score(Context c, Match m) {
        if (m.isPlayed() && m.getHomeScore() != null && m.getAwayScore() != null) {
            return m.getHomeScore() + " - " + m.getAwayScore();
        }
        return c.getString(R.string.mx_vs);
    }
}