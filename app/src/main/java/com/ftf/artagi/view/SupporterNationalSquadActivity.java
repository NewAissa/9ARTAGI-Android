
package com.ftf.artagi.view;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.MatchDao;
import com.ftf.artagi.dao.SquadDbHelper;
import com.ftf.artagi.model.Match;
import com.ftf.artagi.model.Player;
import com.ftf.artagi.model.SquadData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class SupporterNationalSquadActivity extends AppCompatActivity {

    private static final long FORTY_EIGHT_HOURS =
            48L * 60L * 60L * 1000L;

    private MatchDao matchDao;
    private SquadDbHelper squadDbHelper;

    private TextView tvStatus;
    private TextView tvMatchTitle;
    private TextView tvMatchDate;
    private TextView tvFormation;

    private TextView tvCoachName;
    private ImageView ivCoach;

    private View coachContainer;

    private SquadPitchView pitchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_supporter_national_squad);

        matchDao = new MatchDao(this);
        squadDbHelper = new SquadDbHelper(this);

        initializeViews();

        loadNationalSquad();
    }

    // --------------------------------------------------
    // INITIALIZE VIEWS
    // --------------------------------------------------

    private void initializeViews() {

        tvStatus = findViewById(R.id.tvSquadStatus);
        tvMatchTitle = findViewById(R.id.tvMatchTitle);
        tvMatchDate = findViewById(R.id.tvMatchDate);
        tvFormation = findViewById(R.id.tvFormation);

        tvCoachName = findViewById(R.id.tvCoachName);
        ivCoach = findViewById(R.id.ivCoach);

        coachContainer = findViewById(R.id.coachContainer);

        pitchView = findViewById(R.id.squadPitchView);
    }

    // --------------------------------------------------
    // LOAD NATIONAL SQUAD
    // --------------------------------------------------

    private void loadNationalSquad() {

        hidePitch();

        // Retrieve published scheduled matches.

        List<Match> matches = matchDao.getAll(
                Match.STATUS_SCHEDULED,
                false
        );

        if (matches == null || matches.isEmpty()) {

            showStatus(getString(R.string.no_upcoming_match));

            return;
        }

        long now = System.currentTimeMillis();

        Match nextMatch = null;

        long closestMatchTime = Long.MAX_VALUE;

        // Find the closest upcoming match.
        // This does not depend on database ordering.

        for (Match match : matches) {

            if (match == null) {
                continue;
            }

            long matchTime = parseMatchDate(match.getDateTime());

            if (matchTime > now && matchTime < closestMatchTime) {

                closestMatchTime = matchTime;

                nextMatch = match;
            }
        }

        if (nextMatch == null) {

            showStatus(
                    getString(R.string.no_upcoming_match)
            );

            return;
        }

        long matchTime = closestMatchTime;

        // Check the 48-hour window.

        if (matchTime - now > FORTY_EIGHT_HOURS) {

            showStatus(
                    getString(R.string.no_match_48_hours)
            );

            return;
        }

        // Display match information.

        displayMatchInformation(nextMatch);

        // Retrieve the published squad.

        SquadData squad =
                squadDbHelper.getPublishedSquadForMatch(
                        nextMatch.getId()
                );

        if (squad == null) {

            showStatus(
                    getString(R.string.lineup_not_published)
            );

            return;
        }

        // Validate the official starting XI.

        if (squad.getPlayers() == null ||
                squad.getPlayers().size() != 11) {

            showStatus(
                    getString(R.string.lineup_incomplete)
            );

            return;
        }

        // Display the official squad.

        displaySquad(squad);
    }

    // --------------------------------------------------
    // DISPLAY MATCH INFORMATION
    // --------------------------------------------------

    private void displayMatchInformation(Match match) {

        tvMatchTitle.setText(
                match.getHomeTeam() + "  VS  " + match.getAwayTeam()
        );

        tvMatchDate.setText(
                formatMatchDate(match.getDateTime())
        );

        tvFormation.setText("");
    }

    // --------------------------------------------------
    // DISPLAY NATIONAL SQUAD
    // --------------------------------------------------

    private void displaySquad(SquadData squad) {

        // Display formation.

        tvFormation.setText(
                getString(
                        R.string.formation_value,
                        squad.getFormation()
                )
        );

        tvFormation.setVisibility(View.VISIBLE);

        // Display football pitch.

        pitchView.setVisibility(View.VISIBLE);

        pitchView.setFormation(squad.getFormation());

        // Assign the 11 starting players.

        for (int i = 0; i < squad.getPlayers().size(); i++) {

            Player player = squad.getPlayers().get(i);

            if (player != null) {

                pitchView.assignPlayer(i, player);
            }
        }

        // Hide status message.

        tvStatus.setVisibility(View.GONE);

        // Display coach profile.

        loadCoachProfile();

        if (coachContainer != null) {

            coachContainer.setVisibility(View.VISIBLE);
        }
    }

    // --------------------------------------------------
    // COACH PROFILE
    // --------------------------------------------------

    private void loadCoachProfile() {

        // Coach name configured in strings.xml.

        String coachName = getString(
                R.string.national_coach_name
        );

        tvCoachName.setText(coachName);

        tvCoachName.setVisibility(View.VISIBLE);

        ivCoach.setVisibility(View.VISIBLE);

        // Default coach image.

        ivCoach.setImageResource(
                android.R.drawable.ic_menu_myplaces
        );
    }

    // --------------------------------------------------
    // HIDE SQUAD CONTENT
    // --------------------------------------------------

    private void hidePitch() {

        pitchView.setVisibility(View.GONE);

        tvFormation.setVisibility(View.GONE);

        tvStatus.setVisibility(View.VISIBLE);

        tvCoachName.setVisibility(View.GONE);

        ivCoach.setVisibility(View.GONE);

        if (coachContainer != null) {

            coachContainer.setVisibility(View.GONE);
        }
    }

    // --------------------------------------------------
    // DISPLAY STATUS MESSAGE
    // --------------------------------------------------

    private void showStatus(String message) {

        hidePitch();

        tvStatus.setText(message);
    }

    // --------------------------------------------------
    // PARSE MATCH DATE
    // --------------------------------------------------

    private long parseMatchDate(String value) {

        if (value == null || value.trim().isEmpty()) {

            return -1;
        }

        String[] patterns = {

                "yyyy-MM-dd'T'HH:mm:ssXXX",

                "yyyy-MM-dd'T'HH:mmXXX",

                "yyyy-MM-dd'T'HH:mm:ss'Z'",

                "yyyy-MM-dd'T'HH:mm:ss",

                "yyyy-MM-dd HH:mm:ss",

                "yyyy-MM-dd HH:mm",

                "dd/MM/yyyy HH:mm"
        };

        for (String pattern : patterns) {

            try {

                SimpleDateFormat sdf = new SimpleDateFormat(
                        pattern,
                        Locale.US
                );

                sdf.setLenient(false);

                if (pattern.endsWith("'Z'")) {

                    sdf.setTimeZone(
                            TimeZone.getTimeZone("UTC")
                    );
                }

                Date date = sdf.parse(value);

                if (date != null) {

                    return date.getTime();
                }

            } catch (Exception ignored) {

                // Try the next supported date format.
            }
        }

        return -1;
    }

    // --------------------------------------------------
    // FORMAT MATCH DATE
    // --------------------------------------------------

    private String formatMatchDate(String value) {

        long timestamp = parseMatchDate(value);

        if (timestamp < 0) {

            return value;
        }

        SimpleDateFormat sdf = new SimpleDateFormat(
                "EEEE, dd MMMM yyyy • HH:mm",
                Locale.getDefault()
        );

        return sdf.format(new Date(timestamp));
    }

    // --------------------------------------------------
    // REFRESH ACTIVITY
    // --------------------------------------------------

    @Override
    protected void onResume() {

        super.onResume();

        if (matchDao != null && squadDbHelper != null) {

            loadNationalSquad();
        }
    }

    // --------------------------------------------------
    // CLOSE DATABASE
    // --------------------------------------------------

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (squadDbHelper != null) {

            squadDbHelper.close();
        }
    }
}
