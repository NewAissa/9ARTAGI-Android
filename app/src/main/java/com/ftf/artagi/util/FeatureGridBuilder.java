package com.ftf.artagi.util;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.ftf.artagi.R;

/** Builds the 4 feature tiles (Matches, News, Squad, Support) with the existing item_feature_tile layout. */
public final class FeatureGridBuilder {

    public static final int MATCHES = 0;
    public static final int NEWS = 1;
    public static final int SQUAD = 2;
    public static final int SUPPORT = 3;

    public interface OnTileClick {
        void onClick(int index);
    }

    private static final int[] ICONS = {
            R.drawable.ic_trophy, R.drawable.ic_news, R.drawable.ic_squad, R.drawable.ic_support
    };
    private static final int[] TITLES = {
            R.string.tile_matches, R.string.tile_news, R.string.tile_squad, R.string.tile_complaints
    };
    private static final int[] SUBTITLES = {
            R.string.feat_sub_matches, R.string.feat_sub_news, R.string.feat_sub_squad, R.string.feat_sub_support
    };

    private FeatureGridBuilder() { }

    public static void build(Activity activity, boolean guest, OnTileClick listener) {
        GridLayout grid = activity.findViewById(R.id.featureGrid);
        grid.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(activity);
        int margin = (int) (5 * activity.getResources().getDisplayMetrics().density);

        for (int i = 0; i < TITLES.length; i++) {
            final int index = i;
            View tile = inflater.inflate(R.layout.item_feature_tile, grid, false);
            ((ImageView) tile.findViewById(R.id.tileIcon)).setImageResource(ICONS[i]);
            ((TextView) tile.findViewById(R.id.tileTitle)).setText(TITLES[i]);
            ((TextView) tile.findViewById(R.id.tileSubtitle)).setText(SUBTITLES[i]);
            // The lock icon shows only on "Support" for visitors
            tile.findViewById(R.id.tileLock).setVisibility(guest && i == SUPPORT ? View.VISIBLE : View.GONE);
            tile.setOnClickListener(v -> listener.onClick(index));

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