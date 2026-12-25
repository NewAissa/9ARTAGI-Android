package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.util.BottomNavHelper;
import com.ftf.artagi.util.BottomNavHelper.Tab;
import com.ftf.artagi.util.LocaleHelper;
import com.ftf.artagi.util.LoginGate;
import com.ftf.artagi.util.WindowInsetsHelper;

/**
 * Visitor dashboard: every feature is visible, but using one asks the visitor to log in.
 */
public class VisitorHomeActivity extends AppCompatActivity {

    private static final int[] ICONS = {
            R.drawable.ic_trophy, R.drawable.ic_news, R.drawable.ic_squad,
            R.drawable.ic_ticket, R.drawable.ic_shop, R.drawable.ic_support
    };

    private static final int[] TITLES = {
            R.string.tile_matches, R.string.tile_news, R.string.tile_squad,
            R.string.tile_tickets, R.string.tile_shop, R.string.tile_complaints
    };

    private static final int[] SUBTITLES = {
            R.string.feat_sub_matches, R.string.feat_sub_news, R.string.feat_sub_squad,
            R.string.feat_sub_tickets, R.string.feat_sub_shop, R.string.feat_sub_support
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_home);
        WindowInsetsHelper.apply(this);
        TextView lang = findViewById(R.id.btnLanguage);
        lang.setText(LocaleHelper.currentName());
        lang.setOnClickListener(v -> LocaleHelper.showPicker(this));
        findViewById(R.id.btnHeaderLogin).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));

        View.OnClickListener register = v ->
                startActivity(new Intent(this, RegisterActivity.class));
        findViewById(R.id.btnHeaderRegister).setOnClickListener(register);
        findViewById(R.id.btnBannerRegister).setOnClickListener(register);

        buildFeatureGrid();

        BottomNavHelper.bind(this, Tab.HOME, tab -> {
            if (tab != Tab.HOME) {
                LoginGate.show(this, titleFor(tab));
            }
        });
    }

    private void buildFeatureGrid() {

        GridLayout grid = findViewById(R.id.featureGrid);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < TITLES.length; i++) {

            View tile = inflater.inflate(R.layout.item_feature_tile, grid, false);

            ((android.widget.ImageView) tile.findViewById(R.id.tileIcon))
                    .setImageResource(ICONS[i]);
            ((TextView) tile.findViewById(R.id.tileTitle)).setText(TITLES[i]);
            ((TextView) tile.findViewById(R.id.tileSubtitle)).setText(SUBTITLES[i]);

            int title = TITLES[i];
            tile.setOnClickListener(v -> LoginGate.show(this, title));

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            int m = dp(5);
            lp.setMargins(m, m, m, m);
            tile.setLayoutParams(lp);

            grid.addView(tile);
        }
    }

    private int titleFor(Tab tab) {
        switch (tab) {
            case NEWS:
                return R.string.tile_news;
            case TICKETS:
                return R.string.tile_tickets;
            case CALENDAR:
                return R.string.tile_matches;
            default:
                return R.string.nav_profile;
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
