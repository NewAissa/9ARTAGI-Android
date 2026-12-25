package com.ftf.artagi.view;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.UserDao;
import com.ftf.artagi.model.User;
import com.ftf.artagi.util.BottomNavHelper;
import com.ftf.artagi.util.BottomNavHelper.Tab;
import com.ftf.artagi.util.LocaleHelper;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;
import com.ftf.artagi.util.SupporterNavigator;
import com.ftf.artagi.util.WindowInsetsHelper;

public class MyProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            Navigator.logoutToHome(this);
            finish();
            return;
        }

        User user = new UserDao(this).getUserById(session.getUserId());

        if (user == null) {
            Navigator.logoutToHome(this);
            finish();
            return;
        }

        setContentView(R.layout.activity_my_profile);
        WindowInsetsHelper.apply(this);

        ((TextView) findViewById(R.id.tvAvatar))
                .setText(SupporterNavigator.initials(user.getFullName()));
        ((TextView) findViewById(R.id.tvName)).setText(user.getFullName());
        ((TextView) findViewById(R.id.tvRoleChip)).setText(roleLabel(user.getRole()));

        LinearLayout card = findViewById(R.id.infoCard);
        addRow(card, R.string.supporter_full_name, user.getFullName());
        addRow(card, R.string.supporter_email, user.getEmail());
        addRow(card, R.string.supporter_phone, user.getPhone());
        addRow(card, R.string.supporter_role, getString(roleLabel(user.getRole())));

        TextView btnLanguage = findViewById(R.id.btnLanguage);
        btnLanguage.setText(getString(R.string.language_button, LocaleHelper.currentName()));
        btnLanguage.setOnClickListener(v -> LocaleHelper.showPicker(this));

        findViewById(R.id.btnLogout)
                .setOnClickListener(v -> Navigator.logoutToHome(this));

        BottomNavHelper.bind(this, Tab.PROFILE,
                tab -> SupporterNavigator.open(this, tab));
    }

    private void addRow(LinearLayout card, int label, String value) {
        View row = getLayoutInflater().inflate(R.layout.item_info_row, card, false);

        ((TextView) row.findViewById(R.id.rowLabel)).setText(label);
        ((TextView) row.findViewById(R.id.rowValue)).setText(
                value == null || value.trim().isEmpty()
                        ? getString(R.string.supporter_not_provided)
                        : value);

        card.addView(row);
    }

    private int roleLabel(String role) {
        return User.ROLE_ADMIN.equals(role)
                ? R.string.role_admin
                : R.string.role_supporter;
    }
}