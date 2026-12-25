package com.ftf.artagi.view;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.ftf.artagi.util.WindowInsetsHelper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.DbHelper;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;

/**
 * Intro screen. The view is built in Java code (no XML layout):
 * the 9ARTAGI logo zooms out on a cream background (60% opacity),
 * then the explicit intent opens the home page.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long ZOOM_DURATION_MS = 1700;
    private static final long PAUSE_AFTER_ZOOM_MS = 700;
    private static final float START_SCALE = 2.4f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Root: cream background with 60% opacity
        FrameLayout root = new FrameLayout(this);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setBackgroundColor(ContextCompat.getColor(this, R.color.cream_60));

        // Logo, centered, 62% of the screen width
        int logoWidth = (int) (getResources().getDisplayMetrics().widthPixels * 0.62f);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_9artagi);
        logo.setAdjustViewBounds(true);
        logo.setContentDescription(getString(R.string.cd_logo_9artagi));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                logoWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(logo, lp);
        setContentView(root);

        // Zoom out: starts big and transparent, shrinks to normal size
        logo.setScaleX(START_SCALE);
        logo.setScaleY(START_SCALE);
        logo.setAlpha(0f);
        logo.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(ZOOM_DURATION_MS)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Open (create) the local database in the background during the intro
        new Thread(() -> new DbHelper(getApplicationContext()).getWritableDatabase()).start();

        // Explicit intent when the animation is finished:
        // logged-in user -> his dashboard, otherwise -> home page
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(SplashActivity.this);
            Intent next = session.isLoggedIn()
                    ? Navigator.dashboardFor(SplashActivity.this, session.getRole())
                    : new Intent(SplashActivity.this, HomeActivity.class);
            startActivity(next);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, ZOOM_DURATION_MS + PAUSE_AFTER_ZOOM_MS);
    }
}
