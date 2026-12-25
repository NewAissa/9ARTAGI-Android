package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.MatchDbHelper;
import com.ftf.artagi.dao.NewsDbHelper;
import com.ftf.artagi.dao.SquadDbHelper;
import com.ftf.artagi.dao.UserDao;
import com.ftf.artagi.model.User;
import com.ftf.artagi.util.AdminNavHelper;
import com.ftf.artagi.util.BottomNavHelper.Tab;
import com.ftf.artagi.util.LocaleHelper;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;
import com.ftf.artagi.util.WindowInsetsHelper;

/** 9ARTAGI administration dashboard (supporter-style design). */
public class AdminDashboardActivity extends AppCompatActivity {

    private static final int[] ICONS = {
            R.drawable.ic_trophy, R.drawable.ic_news,
            R.drawable.ic_squad, R.drawable.ic_user
    };

    private static final int[] TITLES = {
            R.string.tile_matches, R.string.tile_news,
            R.string.tile_squad, R.string.adm_tile_supporters
    };

    private static final int[] SUBTITLES = {
            R.string.adm_sub_matches, R.string.adm_sub_news,
            R.string.adm_sub_squad, R.string.adm_sub_supporters
    };

    private static final Class<?>[] TARGETS = {
            MatchManagementActivity.class, MediaNewsManagementActivity.class,
            SquadManagementActivity.class, SupporterManagementActivity.class
    };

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

        setContentView(R.layout.activity_admin_dashboard);
        WindowInsetsHelper.apply(this);

        ((TextView) findViewById(R.id.tvWelcome)).setText(
                getString(R.string.welcome_user, session.getName()));

        TextView language = findViewById(R.id.btnLanguage);
        language.setText(LocaleHelper.currentName());
        language.setOnClickListener(v -> LocaleHelper.showPicker(this));

        findViewById(R.id.btnLogout)
                .setOnClickListener(v -> Navigator.logoutToHome(this));

        buildTiles();
        AdminNavHelper.bind(this, Tab.HOME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Numbers refresh after the admin adds a match, player or publication.
        if (findViewById(R.id.statSupporters) != null) {
            refreshStatistics();
        }
    }

    private void refreshStatistics() {

        setStat(R.id.statSupporters,
                new UserDao(this).getSupporterCount(UserDao.FILTER_ALL));

        MatchDbHelper matches = new MatchDbHelper(this);
        setStat(R.id.statMatches, matches.countAll());
        matches.close();

        SquadDbHelper squad = new SquadDbHelper(this);
        setStat(R.id.statPlayers, squad.getAllPlayers().size());
        squad.close();

        NewsDbHelper news = new NewsDbHelper(this);
        setStat(R.id.statNews, news.getAllPosts().size());
        news.close();
    }

    private void setStat(int viewId, long value) {
        ((TextView) findViewById(viewId)).setText(String.valueOf(value));
    }

    private void buildTiles() {

        GridLayout grid = findViewById(R.id.featureGrid);
        LayoutInflater inflater = LayoutInflater.from(this);
        int margin = (int) (5 * getResources().getDisplayMetrics().density);

        for (int i = 0; i < TITLES.length; i++) {

            View tile = inflater.inflate(R.layout.item_feature_tile, grid, false);

            ((ImageView) tile.findViewById(R.id.tileIcon)).setImageResource(ICONS[i]);
            ((TextView) tile.findViewById(R.id.tileTitle)).setText(TITLES[i]);
            ((TextView) tile.findViewById(R.id.tileSubtitle)).setText(SUBTITLES[i]);
            tile.findViewById(R.id.tileLock).setVisibility(View.GONE);

            Class<?> target = TARGETS[i];
            tile.setOnClickListener(v -> startActivity(new Intent(this, target)));

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.setMargins(margin, margin, margin, margin);
            tile.setLayoutParams(lp);

            grid.addView(tile);
        }
    }
}