package com.ftf.artagi.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ftf.artagi.R;
import com.ftf.artagi.model.Match;
import com.ftf.artagi.util.CountryFlags;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Supporter calendar cards: flag, team name, score or time, date and stadium. */
public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.VH> {

    public interface Listener {
        void onOpen(Match match);
    }

    private static final String[] DATE_PATTERNS = {
            "yyyy-MM-dd HH:mm", "yyyy-MM-dd'T'HH:mm", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd"
    };

    private final Context context;
    private final Listener listener;
    private final List<Match> items = new ArrayList<>();

    public MatchAdapter(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setItems(List<Match> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(context)
                .inflate(R.layout.item_match_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        Match m = items.get(position);
        String status = Match.normalizeStatus(m.getStatus());

        h.competition.setText(m.getCompetition() == null ? ""
                : m.getCompetition().toUpperCase(Locale.getDefault()));

        bindTeam(h.homeFlag, h.homeName, m.getHomeTeam());
        bindTeam(h.awayFlag, h.awayName, m.getAwayTeam());

        bindStatus(h.status, status);

        boolean showScore = (Match.STATUS_PLAYED.equals(status)
                || Match.STATUS_LIVE.equals(status))
                && m.getHomeScore() != null && m.getAwayScore() != null;

        h.center.setText(showScore
                ? m.getHomeScore() + " - " + m.getAwayScore() : "VS");

        Date date = parse(m.getDateTime());
        String raw = m.getDateTime() == null ? "" : m.getDateTime().trim();

        h.time.setText(date != null && raw.length() > 10
                ? new SimpleDateFormat("HH:mm", Locale.getDefault()).format(date) : "");
        h.date.setText(date != null
                ? new SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault()).format(date)
                : raw);
        h.venue.setText(m.getVenue() == null ? "" : m.getVenue());

        h.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOpen(m);
            }
        });
    }

    private void bindTeam(TextView flag, TextView name, String team) {

        String code = CountryFlags.guessCode(team);
        String value = team == null ? "" : team.trim();

        if (code != null) {
            flag.setText(CountryFlags.emoji(code));
            flag.setTextSize(30);
            flag.setTypeface(null, Typeface.NORMAL);
        } else {
            flag.setText(value.length() > 3
                    ? value.substring(0, 3).toUpperCase(Locale.ROOT)
                    : value.toUpperCase(Locale.ROOT));
            flag.setTextSize(15);
            flag.setTypeface(null, Typeface.BOLD);
        }

        name.setText(CountryFlags.displayName(value));
    }

    private void bindStatus(TextView chip, String status) {

        int bg;
        int fg = Color.WHITE;
        int label;

        switch (status) {
            case Match.STATUS_LIVE:
                label = R.string.cal_live;
                bg = ContextCompat.getColor(context, R.color.red);
                break;
            case Match.STATUS_PLAYED:
                label = R.string.cal_fulltime;
                bg = ContextCompat.getColor(context, R.color.black);
                break;
            case Match.STATUS_POSTPONED:
                label = R.string.cal_postponed;
                bg = 0x1F171311;
                fg = 0x99171311;
                break;
            default:
                label = R.string.cal_upcoming;
                bg = ContextCompat.getColor(context, R.color.red);
                break;
        }

        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(60f);
        shape.setColor(bg);

        chip.setText(label);
        chip.setTextColor(fg);
        chip.setBackground(shape);
    }

    private Date parse(String value) {
        if (value == null) {
            return null;
        }
        String v = value.trim();
        for (String pattern : DATE_PATTERNS) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(pattern, Locale.US);
                f.setLenient(false);
                return f.parse(v);
            } catch (Exception ignored) {
                // try the next format
            }
        }
        return null;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView competition, status, homeFlag, homeName, awayFlag, awayName;
        final TextView center, time, date, venue;

        VH(@NonNull View v) {
            super(v);
            competition = v.findViewById(R.id.tvCompetition);
            status = v.findViewById(R.id.tvStatus);
            homeFlag = v.findViewById(R.id.tvHomeFlag);
            homeName = v.findViewById(R.id.tvHomeName);
            awayFlag = v.findViewById(R.id.tvAwayFlag);
            awayName = v.findViewById(R.id.tvAwayName);
            center = v.findViewById(R.id.tvCenter);
            time = v.findViewById(R.id.tvTime);
            date = v.findViewById(R.id.tvDate);
            venue = v.findViewById(R.id.tvVenue);
        }
    }
}