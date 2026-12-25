package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.util.BottomNavHelper;
import com.ftf.artagi.util.BottomNavHelper.Tab;
import com.ftf.artagi.util.FeatureGridBuilder;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;
import com.ftf.artagi.util.WindowInsetsHelper;

/** Visitor space (no account). Logged-in supporters are sent to SupporterHomeActivity. */
public class SupporterDashboardActivity extends AppCompatActivity {

    public static final String EXTRA_GUEST = "extra_guest";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean guest = getIntent().getBooleanExtra(EXTRA_GUEST, false);
        if (!guest) {
            if (new SessionManager(this).isLoggedIn()) {
                startActivity(new Intent(this, SupporterHomeActivity.class));
                finish();

            } else {
                Navigator.logoutToHome(this);
            }
            return;
        }

        // Same professional design as the supporter home
        setContentView(R.layout.activity_supporter_home);
        WindowInsetsHelper.apply(this);

        ((TextView) findViewById(R.id.tvAvatar)).setText("?");
        ((TextView) findViewById(R.id.tvGreeting)).setText(R.string.welcome_visitor);
        ((TextView) findViewById(R.id.tvRole)).setText(R.string.role_visitor);

        View login = findViewById(R.id.btnLoginVisitor);
        login.setVisibility(View.VISIBLE);
        login.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));

        FeatureGridBuilder.build(this, true, index -> {

            if (index == FeatureGridBuilder.MATCHES) {

                startActivity(new Intent(this, MatchesActivity.class));

            } else if (index == FeatureGridBuilder.NEWS) {

                startActivity(new Intent(this, NewsFeedActivity.class));

            } else if (index == FeatureGridBuilder.SQUAD) {

                startActivity(new Intent(
                        this,
                        SupporterNationalSquadActivity.class
                ));

            } else if (index == FeatureGridBuilder.SUPPORT) {

                Toast.makeText(
                        this,
                        R.string.msg_login_required,
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        this,
                        R.string.coming_soon,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
        // Visitors can only stay on Home: other tabs ask to log in
        BottomNavHelper.bind(this, Tab.HOME, tab -> {
            if (tab != Tab.HOME) {
                Toast.makeText(this, R.string.msg_login_required, Toast.LENGTH_SHORT).show();
            }
        });
    }

}