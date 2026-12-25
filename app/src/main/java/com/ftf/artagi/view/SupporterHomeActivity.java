package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.model.User;
import com.ftf.artagi.util.BottomNavHelper;
import com.ftf.artagi.util.BottomNavHelper.Tab;
import com.ftf.artagi.util.FeatureGridBuilder;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;
import com.ftf.artagi.util.SupporterNavigator;
import com.ftf.artagi.util.WindowInsetsHelper;

/** Home of the logged-in supporter. */
public class SupporterHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn() || User.ROLE_ADMIN.equals(session.getRole())) {
            Navigator.logoutToHome(this);
            finish();
            return;
        }

        setContentView(R.layout.activity_supporter_home);
        WindowInsetsHelper.apply(this);

        String name = session.getName();
        ((TextView) findViewById(R.id.tvAvatar)).setText(SupporterNavigator.initials(name));
        ((TextView) findViewById(R.id.tvGreeting)).setText(getString(R.string.welcome_user, name));

        FeatureGridBuilder.build(this, false, index -> {

            if (index == FeatureGridBuilder.MATCHES) {

                startActivity(new Intent(this, MatchesActivity.class));

            } else if (index == FeatureGridBuilder.NEWS) {

                startActivity(new Intent(this, NewsFeedActivity.class));

            } else if (index == FeatureGridBuilder.SQUAD) {

                startActivity(new Intent(
                        this,
                        SupporterNationalSquadActivity.class
                ));

            } else {

                SupporterNavigator.comingSoon(this);
            }
        });
        BottomNavHelper.bind(this, Tab.HOME, tab -> SupporterNavigator.open(this, tab));
    }
}