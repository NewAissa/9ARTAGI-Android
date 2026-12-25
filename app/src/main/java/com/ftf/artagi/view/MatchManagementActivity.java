package com.ftf.artagi.view;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.MatchDbHelper;
import com.ftf.artagi.model.Match;
import com.ftf.artagi.model.User;
import com.ftf.artagi.util.AdminNavHelper;
import com.ftf.artagi.util.BottomNavHelper.Tab;
import com.ftf.artagi.util.CountryFlags;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;
import com.ftf.artagi.util.WindowInsetsHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MatchManagementActivity extends AppCompatActivity {

    // Written to the database as "yyyy-MM-dd HH:mm".
    // If your seeded matches use another format (see SeedData), change it here.
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    private static final String[] STATUS_LABELS = {
            "Upcoming", "Live", "Finished", "Postponed"
    };

    private static final String[] STATUS_CODES = {
            Match.STATUS_SCHEDULED, Match.STATUS_LIVE,
            Match.STATUS_PLAYED, Match.STATUS_POSTPONED
    };

    private MatchDbHelper database;

    private ListView listMatches;
    private EditText etSearch;
    private TextView tvEmpty;
    private TextView tvTotal;
    private TextView tvUpcoming;
    private TextView tvLive;
    private TextView tvFinished;

    private final List<Match> allMatches = new ArrayList<>();
    private final List<Match> filteredMatches = new ArrayList<>();
    private AdminMatchAdapter adapter;

    private int red;
    private int black;
    private int muted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);

        if (!session.isLoggedIn()
                || !User.ROLE_ADMIN.equals(session.getRole())) {
            Navigator.logoutToHome(this);
            finish();
            return;
        }

        setContentView(R.layout.activity_match_management);
        WindowInsetsHelper.apply(this);

        red = ContextCompat.getColor(this, R.color.red);
        black = ContextCompat.getColor(this, R.color.black);
        muted = 0x99171311;

        database = new MatchDbHelper(this);

        listMatches = findViewById(R.id.listMatches);
        etSearch = findViewById(R.id.etSearchMatches);
        tvEmpty = findViewById(R.id.tvEmptyMatches);
        tvTotal = findViewById(R.id.tvTotalMatches);
        tvUpcoming = findViewById(R.id.tvUpcoming);
        tvLive = findViewById(R.id.tvLive);
        tvFinished = findViewById(R.id.tvFinished);

        adapter = new AdminMatchAdapter();
        listMatches.setAdapter(adapter);
        listMatches.setOnItemClickListener((p, v, pos, id) ->
                showMatchDialog(filteredMatches.get(pos)));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddMatch).setOnClickListener(v -> showMatchDialog(null));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        AdminNavHelper.bind(this, Tab.CALENDAR);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) {
            loadMatches();
        }
    }

    // ---------------------------------------------------------------- data

    private void loadMatches() {

        allMatches.clear();

        for (Match m : database.getAllMatches()) {
            // Old rows saved "Upcoming"/"Finished": convert them once so
            // supporters can see these matches.
            String fixed = Match.normalizeStatus(m.getStatus());
            if (!fixed.equals(m.getStatus())) {
                m.setStatus(fixed);
                database.updateMatch(m);
            }
            allMatches.add(m);
        }

        int upcoming = 0;
        int live = 0;
        int finished = 0;

        for (Match m : allMatches) {
            if (m.isLive()) {
                live++;
            } else if (m.isPlayed()) {
                finished++;
            } else if (m.isScheduled()) {
                upcoming++;
            }
        }

        tvTotal.setText(String.valueOf(allMatches.size()));
        tvUpcoming.setText(String.valueOf(upcoming));
        tvLive.setText(String.valueOf(live));
        tvFinished.setText(String.valueOf(finished));

        applyFilter();
    }

    private void applyFilter() {

        String q = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);

        filteredMatches.clear();

        for (Match m : allMatches) {
            String text = (safe(m.getHomeTeam()) + " " + safe(m.getAwayTeam()) + " "
                    + safe(m.getCompetition()) + " " + safe(m.getVenue()))
                    .toLowerCase(Locale.ROOT);
            if (text.contains(q)) {
                filteredMatches.add(m);
            }
        }

        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(filteredMatches.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ---------------------------------------------------------- add / edit

    private static final class TeamField {
        final LinearLayout row;
        final AutoCompleteTextView input;

        TeamField(LinearLayout row, AutoCompleteTextView input) {
            this.row = row;
            this.input = input;
        }
    }

    private TeamField createTeamField(String initial) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView flag = new TextView(this);
        flag.setGravity(Gravity.CENTER);
        flag.setTextSize(24);
        row.addView(flag, new LinearLayout.LayoutParams(dp(48), dp(44)));

        AutoCompleteTextView input = new AutoCompleteTextView(this);
        input.setHint("Type a country, e.g. France");
        input.setSingleLine(true);
        input.setTextSize(14);
        input.setThreshold(1);
        input.setBackgroundTintList(ColorStateList.valueOf(red));
        input.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, CountryFlags.all()));

        input.setOnItemClickListener((parent, v, pos, id) -> {
            CountryFlags.Country c = (CountryFlags.Country) parent.getItemAtPosition(pos);
            input.setText(c.nameEn, false);
            input.setSelection(input.length());
        });

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                String code = CountryFlags.guessCode(s.toString());
                flag.setText(code == null ? "⚽" : CountryFlags.emoji(code));
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        input.setText(initial == null ? "" : initial, false);

        row.addView(input, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        return new TeamField(row, input);
    }

    private void showMatchDialog(Match existing) {

        boolean editing = existing != null;

        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT, Locale.US);
        String today = dateFormat.format(Calendar.getInstance().getTime());

        String rawDate = editing && existing.getDateTime() != null
                ? existing.getDateTime().trim() : "";
        String initialDate = rawDate.length() >= 10 ? rawDate.substring(0, 10) : today;
        String initialTime = rawDate.length() >= 16 ? rawDate.substring(11, 16) : "20:00";

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), dp(8));

        TeamField home = createTeamField(editing ? existing.getHomeTeam() : "Tunisia");
        TeamField away = createTeamField(editing ? existing.getAwayTeam() : "");

        EditText competition = createInput("International Friendly, World Cup...");
        EditText stadium = createInput("Stadium");
        EditText date = createInput("Match date");
        EditText time = createInput("Kick-off time");
        EditText homeScore = createInput("Home score");
        EditText awayScore = createInput("Opponent score");

        homeScore.setInputType(2);
        awayScore.setInputType(2);

        date.setFocusable(false);
        time.setFocusable(false);
        date.setText(initialDate);
        time.setText(initialTime);

        date.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog picker = new DatePickerDialog(this, R.style.ArtagiDatePicker,
                    (view, y, m, d) -> date.setText(
                            String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH));
            picker.show();
            redButtons(picker);
        });

        time.setOnClickListener(v -> {
            TimePickerDialog picker = new TimePickerDialog(this, R.style.ArtagiDatePicker,
                    (view, h, min) -> time.setText(
                            String.format(Locale.US, "%02d:%02d", h, min)),
                    20, 0, true);
            picker.show();
            redButtons(picker);
        });


        Spinner status = new Spinner(this);
        status.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, STATUS_LABELS));

        CheckBox publish = new CheckBox(this);
        publish.setText("Show this match to supporters");
        publish.setTextSize(13);
        publish.setButtonTintList(ColorStateList.valueOf(red));
        publish.setChecked(!editing || existing.isPublished());

        if (editing) {
            competition.setText(existing.getCompetition());
            stadium.setText(existing.getVenue());

            String normalized = Match.normalizeStatus(existing.getStatus());
            for (int i = 0; i < STATUS_CODES.length; i++) {
                if (STATUS_CODES[i].equals(normalized)) {
                    status.setSelection(i);
                }
            }
            if (existing.getHomeScore() != null) {
                homeScore.setText(String.valueOf(existing.getHomeScore()));
            }
            if (existing.getAwayScore() != null) {
                awayScore.setText(String.valueOf(existing.getAwayScore()));
            }
        }

        addField(form, "HOME TEAM", home.row);
        addField(form, "OPPONENT", away.row);
        addField(form, "COMPETITION", competition);
        addField(form, "STADIUM", stadium);
        addField(form, "MATCH DATE", date);
        addField(form, "KICK-OFF TIME", time);
        addField(form, "MATCH STATUS", status);
        addField(form, "HOME SCORE", homeScore);
        addField(form, "OPPONENT SCORE", awayScore);
        form.addView(publish);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(editing ? "EDIT MATCH" : "ADD NEW MATCH")
                .setView(scroll)
                .setPositiveButton(editing ? "UPDATE" : "SAVE", null)
                .setNegativeButton("CANCEL", null)
                .setNeutralButton(editing ? "DELETE" : null, null)
                .create();

        dialog.setOnShowListener(d -> {

            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setTextColor(red);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(black);

            save.setOnClickListener(v -> {

                String homeName = home.input.getText().toString().trim();
                String awayName = away.input.getText().toString().trim();
                String comp = competition.getText().toString().trim();
                String ground = stadium.getText().toString().trim();
                String statusCode = STATUS_CODES[status.getSelectedItemPosition()];
                String hs = homeScore.getText().toString().trim();
                String as = awayScore.getText().toString().trim();

                if (homeName.isEmpty() || awayName.isEmpty()) {
                    showError("Select both teams.");
                    return;
                }
                if (homeName.equalsIgnoreCase(awayName)) {
                    showError("Home team and opponent must be different.");
                    return;
                }
                if (comp.isEmpty() || ground.isEmpty()) {
                    showError("Enter the competition and the stadium.");
                    return;
                }
                if (hs.isEmpty() != as.isEmpty()) {
                    showError("Enter both scores or leave both empty.");
                    return;
                }

                Integer score1 = null;
                Integer score2 = null;

                if (!hs.isEmpty()) {
                    try {
                        score1 = Integer.parseInt(hs);
                        score2 = Integer.parseInt(as);
                    } catch (NumberFormatException e) {
                        showError("Enter valid scores.");
                        return;
                    }
                    if (score1 < 0 || score2 < 0) {
                        showError("Scores cannot be negative.");
                        return;
                    }
                }

                if (Match.STATUS_PLAYED.equals(statusCode) && score1 == null) {
                    showError("A finished match needs both scores.");
                    return;
                }
                if (Match.STATUS_SCHEDULED.equals(statusCode)
                        || Match.STATUS_POSTPONED.equals(statusCode)) {
                    score1 = null;
                    score2 = null;
                }

                String lower = comp.toLowerCase(Locale.ROOT);

                Match match = new Match();
                if (editing) {
                    match.setId(existing.getId());
                }
                match.setHomeTeam(homeName);
                match.setAwayTeam(awayName);
                match.setCompetition(comp);
                match.setVenue(ground);
                match.setDateTime(date.getText().toString() + " "
                        + time.getText().toString());
                match.setType(lower.contains("friendly") || lower.contains("amical")
                        ? Match.TYPE_FRIENDLY : Match.TYPE_OFFICIAL);
                match.setStatus(statusCode);
                match.setPublished(publish.isChecked());
                match.setHomeScore(score1);
                match.setAwayScore(score2);

                boolean ok = editing
                        ? database.updateMatch(match) > 0
                        : database.insertMatch(match) > 0;

                if (ok) {
                    Toast.makeText(this,
                            editing ? "Match updated." : "Match created.",
                            Toast.LENGTH_SHORT).show();
                    loadMatches();
                    dialog.dismiss();
                } else {
                    showError("Unable to save the match.");
                }
            });

            if (editing) {
                dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                        .setOnClickListener(v -> confirmDelete(existing, dialog));
            }
        });

        dialog.show();
    }

    private void confirmDelete(Match match, AlertDialog editDialog) {

        new AlertDialog.Builder(this)
                .setTitle("Delete match")
                .setMessage("Delete " + match.getHomeTeam() + " vs "
                        + match.getAwayTeam() + "?")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("DELETE", (d, w) -> {
                    if (database.deleteMatch(match.getId()) > 0) {
                        editDialog.dismiss();
                        Toast.makeText(this, "Match deleted.",
                                Toast.LENGTH_SHORT).show();
                        loadMatches();
                    } else {
                        showError("Unable to delete the match.");
                    }
                })
                .show();
    }

    // -------------------------------------------------------------- list

    private class AdminMatchAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return filteredMatches.size();
        }

        @Override
        public Object getItem(int position) {
            return filteredMatches.get(position);
        }

        @Override
        public long getItemId(int position) {
            return filteredMatches.get(position).getId();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            Match m = filteredMatches.get(position);
            String status = Match.normalizeStatus(m.getStatus());

            LinearLayout card = new LinearLayout(MatchManagementActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(14), dp(14), dp(14));
            card.setBackgroundResource(R.drawable.bg_tile);
            card.setElevation(dp(2));

            // competition + status chip
            LinearLayout top = new LinearLayout(MatchManagementActivity.this);
            top.setGravity(Gravity.CENTER_VERTICAL);

            TextView comp = text(safe(m.getCompetition()).toUpperCase(Locale.ROOT),
                    12, ContextCompat.getColor(MatchManagementActivity.this,
                            R.color.red_dark), true);
            top.addView(comp, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView chip = text(statusLabel(status), 10, Color.WHITE, true);
            chip.setPadding(dp(10), dp(4), dp(10), dp(4));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setCornerRadius(dp(20));
            if (Match.STATUS_PLAYED.equals(status)) {
                chipBg.setColor(black);
            } else if (Match.STATUS_POSTPONED.equals(status)) {
                chipBg.setColor(muted);
            } else {
                chipBg.setColor(red);
            }
            chip.setBackground(chipBg);
            top.addView(chip);
            card.addView(top);

            // flags row
            LinearLayout teams = new LinearLayout(MatchManagementActivity.this);
            teams.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams teamsLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            teamsLp.topMargin = dp(12);

            String center = m.getHomeScore() != null && m.getAwayScore() != null
                    ? m.getHomeScore() + " - " + m.getAwayScore() : "VS";

            teams.addView(teamColumn(m.getHomeTeam()), new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            teams.addView(text(center, 20, red, true));
            teams.addView(teamColumn(m.getAwayTeam()), new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(teams, teamsLp);

            TextView details = text(safe(m.getDateTime()) + "  •  " + safe(m.getVenue()),
                    11, muted, false);
            details.setGravity(Gravity.CENTER);
            details.setPadding(0, dp(10), 0, 0);
            card.addView(details);

            TextView visibility = text(m.isPublished()
                            ? "● Visible to supporters" : "○ Hidden from supporters",
                    11, m.isPublished() ? red : muted, true);
            visibility.setGravity(Gravity.CENTER);
            visibility.setPadding(0, dp(4), 0, 0);
            card.addView(visibility);

            return card;
        }
    }

    private LinearLayout teamColumn(String teamName) {

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView circle = new TextView(this);
        circle.setGravity(Gravity.CENTER);
        circle.setBackgroundResource(R.drawable.bg_flag_circle);

        String code = CountryFlags.guessCode(teamName);
        if (code != null) {
            circle.setText(CountryFlags.emoji(code));
            circle.setTextSize(26);
        } else {
            String t = safe(teamName).trim();
            circle.setText(t.length() > 3 ? t.substring(0, 3).toUpperCase(Locale.ROOT)
                    : t.toUpperCase(Locale.ROOT));
            circle.setTextSize(13);
            circle.setTextColor(red);
            circle.setTypeface(null, Typeface.BOLD);
        }
        col.addView(circle, new LinearLayout.LayoutParams(dp(54), dp(54)));

        TextView name = text(safe(teamName), 13, black, true);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(1);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.setPadding(0, dp(6), 0, 0);
        col.addView(name);

        return col;
    }
    /** Makes OK / CANCEL readable (red) in the date and time pickers. */
    private void redButtons(AlertDialog dialog) {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(red);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(red);
    }
    private String statusLabel(String status) {
        switch (status) {
            case Match.STATUS_LIVE:
                return "LIVE";
            case Match.STATUS_PLAYED:
                return "FINISHED";
            case Match.STATUS_POSTPONED:
                return "POSTPONED";
            default:
                return "UPCOMING";
        }
    }

    // ----------------------------------------------------------- helpers

    private EditText createInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(14);
        e.setBackgroundTintList(ColorStateList.valueOf(red));
        return e;
    }

    private void addField(LinearLayout parent, String label, View input) {

        TextView title = text(label, 11, black, true);
        LinearLayout.LayoutParams t = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        t.topMargin = dp(12);
        parent.addView(title, t);

        LinearLayout.LayoutParams i = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        i.topMargin = dp(2);
        parent.addView(input, i);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }
        return t;
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null) {
            database.close();
        }
    }
}