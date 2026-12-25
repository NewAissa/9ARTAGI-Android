
package com.ftf.artagi.view;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.controller.MatchController;
import com.ftf.artagi.model.Match;
import com.ftf.artagi.util.DateUtil;
import com.ftf.artagi.util.Intents;
import com.ftf.artagi.util.MatchUi;
import com.ftf.artagi.util.WindowInsetsHelper;

/**
 * Displays detailed information about a football match.
 *
 * Features:
 * - Match information and score
 * - Match status and type
 * - Share match details
 * - Add upcoming matches to calendar
 * - Open match venue in Maps
 */
public class MatchDetailActivity extends AppCompatActivity {

    // =====================================================
    // CONSTANTS
    // =====================================================

    public static final String EXTRA_ID = "extra_id";

    // =====================================================
    // ACTIVITY LIFECYCLE
    // =====================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        long matchId = getIntent().getLongExtra(EXTRA_ID, 0);

        MatchController controller = new MatchController(this);
        Match match = controller.get(matchId);

        if (match == null) {
            finish();
            return;
        }

        setContentView(R.layout.activity_match_detail);
        WindowInsetsHelper.apply(this);

        initializeToolbar();
        displayMatchInformation(match);
        initializeActions(match);
    }

    // =====================================================
    // TOOLBAR
    // =====================================================

    private void initializeToolbar() {
        TextView title = findViewById(R.id.tvScreenTitle);
        title.setText(R.string.mx_detail_title);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    // =====================================================
    // MATCH INFORMATION
    // =====================================================

    private void displayMatchInformation(Match match) {

        setText(R.id.tvCompetition, match.getCompetition());

        MatchUi.bindStatus(
                this,
                findViewById(R.id.tvStatus),
                match
        );

        MatchUi.bindTeam(
                findViewById(R.id.tvHomeInit),
                findViewById(R.id.imgHomeLogo),
                match.getHomeTeam()
        );

        MatchUi.bindTeam(
                findViewById(R.id.tvAwayInit),
                findViewById(R.id.imgAwayLogo),
                match.getAwayTeam()
        );

        setText(R.id.tvHomeName, match.getHomeTeam());
        setText(R.id.tvAwayName, match.getAwayTeam());

        setText(R.id.tvScore, MatchUi.score(this, match));

        String typeLabel = Match.TYPE_FRIENDLY.equals(match.getType())
                ? getString(R.string.mx_type_friendly)
                : getString(R.string.mx_type_official);

        setText(R.id.tvType, typeLabel);

        setText(
                R.id.tvDate,
                DateUtil.dateLong(match.getDateTime())
        );

        setText(
                R.id.tvTime,
                DateUtil.time(match.getDateTime())
        );

        setText(R.id.tvVenue, match.getVenue());
    }

    // =====================================================
    // VIEW HELPER
    // =====================================================

    private void setText(int viewId, String value) {
        TextView textView = findViewById(viewId);

        if (textView != null) {
            textView.setText(value != null ? value : "");
        }
    }

    // =====================================================
    // ACTIONS
    // =====================================================

    private void initializeActions(Match match) {
        initializeShareAction(match);
        initializeCalendarAction(match);
        initializeMapAction(match);
    }

    /**
     * Shares match information with other applications.
     */
    private void initializeShareAction(Match match) {

        findViewById(R.id.btnShare).setOnClickListener(v ->
                Intents.shareText(
                        this,
                        getString(R.string.app_name),
                        getString(
                                R.string.mx_share_text,
                                match.getHomeTeam(),
                                match.getAwayTeam(),
                                DateUtil.dateLong(match.getDateTime()),
                                DateUtil.time(match.getDateTime()),
                                match.getVenue()
                        )
                )
        );
    }

    /**
     * Adds upcoming matches to the device calendar.
     */
    private void initializeCalendarAction(Match match) {

        View btnCalendar = findViewById(R.id.btnCalendar);

        if (!match.isScheduled()) {
            btnCalendar.setVisibility(View.GONE);
            return;
        }

        btnCalendar.setOnClickListener(v -> {

            long startTime = DateUtil.millis(match.getDateTime());

            Intent intent = new Intent(Intent.ACTION_INSERT);

            intent.setData(CalendarContract.Events.CONTENT_URI);

            intent.putExtra(
                    CalendarContract.Events.TITLE,
                    match.getHomeTeam() + " - " + match.getAwayTeam()
            );

            intent.putExtra(
                    CalendarContract.Events.EVENT_LOCATION,
                    match.getVenue()
            );

            intent.putExtra(
                    CalendarContract.EXTRA_EVENT_BEGIN_TIME,
                    startTime
            );

            intent.putExtra(
                    CalendarContract.EXTRA_EVENT_END_TIME,
                    startTime + (2 * 60 * 60 * 1000L)
            );

            Intents.startSafely(this, intent);
        });
    }

    /**
     * Opens the match venue in a Maps application.
     */
    private void initializeMapAction(Match match) {

        findViewById(R.id.btnMap).setOnClickListener(v -> {

            String venue = match.getVenue();

            if (venue == null || venue.trim().isEmpty()) {
                return;
            }

            Uri mapUri = Uri.parse(
                    "geo:0,0?q=" + Uri.encode(venue)
            );

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    mapUri
            );

            Intents.startSafely(this, intent);
        });
    }
}
