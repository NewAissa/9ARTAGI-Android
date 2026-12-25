package com.ftf.artagi.view;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.UserDao;
import com.ftf.artagi.model.User;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;
import com.ftf.artagi.util.WindowInsetsHelper;

public class SupporterProfileActivity extends AppCompatActivity {

    private UserDao userDao;
    private long supporterId;

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvRole;
    private TextView tvStatus;

    private Button btnChangeStatus;

    private User currentSupporter;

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

        supporterId = getIntent().getLongExtra("supporter_id", -1);

        if (supporterId <= 0) {
            Toast.makeText(this, R.string.supporter_invalid,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userDao = new UserDao(this);

        createLayout();
        WindowInsetsHelper.apply(this);

        loadSupporter();
    }

    private void createLayout() {

        int red = ContextCompat.getColor(this, R.color.red);
        int redDark = ContextCompat.getColor(this, R.color.red_dark);
        int black = ContextCompat.getColor(this, R.color.black);
        int white = ContextCompat.getColor(this, R.color.white);
        int cream = ContextCompat.getColor(this, R.color.cream_60);

        int padding = dp(22);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padding, padding, padding, padding);
        root.setBackgroundColor(cream);

        TextView title = new TextView(this);
        title.setText(R.string.supporter_profile_title);
        title.setTextSize(25);
        title.setTextColor(redDark);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText(R.string.supporter_profile_subtitle);
        subtitle.setTextSize(14);
        subtitle.setTextColor(0x99171311);

        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.topMargin = dp(6);
        subtitleParams.bottomMargin = dp(24);
        root.addView(subtitle, subtitleParams);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(padding, padding, padding, padding);
        card.setBackgroundColor(white);
        card.setElevation(dp(2));

        tvName = addDetail(card, R.string.supporter_full_name);
        tvEmail = addDetail(card, R.string.supporter_email);
        tvPhone = addDetail(card, R.string.supporter_phone);
        tvRole = addDetail(card, R.string.supporter_role);
        tvStatus = addDetail(card, R.string.supporter_status);

        root.addView(card, matchWrap());

        btnChangeStatus = new Button(this);
        btnChangeStatus.setText(R.string.supporter_change_status);
        btnChangeStatus.setBackgroundTintList(ColorStateList.valueOf(red));
        btnChangeStatus.setTextColor(white);

        LinearLayout.LayoutParams buttonParams = matchWrap();
        buttonParams.topMargin = dp(24);
        root.addView(btnChangeStatus, buttonParams);

        Button btnBack = new Button(this);
        btnBack.setText(R.string.supporter_back);
        btnBack.setBackgroundTintList(ColorStateList.valueOf(black));
        btnBack.setTextColor(white);

        LinearLayout.LayoutParams backParams = matchWrap();
        backParams.topMargin = dp(10);
        root.addView(btnBack, backParams);

        btnBack.setOnClickListener(v -> finish());
        btnChangeStatus.setOnClickListener(v -> showStatusConfirmation());

        setContentView(root);
    }

    private TextView addDetail(LinearLayout parent, int labelResource) {
        TextView view = new TextView(this);

        view.setText(getString(
                R.string.supporter_detail_value,
                getString(labelResource),
                getString(R.string.supporter_loading)
        ));

        view.setTextSize(16);
        view.setTextColor(ContextCompat.getColor(this, R.color.black));
        view.setPadding(0, dp(10), 0, dp(10));

        parent.addView(view, matchWrap());

        return view;
    }

    private void loadSupporter() {

        currentSupporter = userDao.getSupporterById(supporterId);

        if (currentSupporter == null) {
            Toast.makeText(this, R.string.supporter_not_found,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName.setText(getString(
                R.string.supporter_detail_value,
                getString(R.string.supporter_full_name),
                safe(currentSupporter.getFullName())));

        tvEmail.setText(getString(
                R.string.supporter_detail_value,
                getString(R.string.supporter_email),
                safe(currentSupporter.getEmail())));

        tvPhone.setText(getString(
                R.string.supporter_detail_value,
                getString(R.string.supporter_phone),
                safe(currentSupporter.getPhone())));

        tvRole.setText(getString(
                R.string.supporter_detail_value,
                getString(R.string.supporter_role),
                safe(currentSupporter.getRole())));

        boolean active = currentSupporter.isActive();

        tvStatus.setText(getString(
                R.string.supporter_detail_value,
                getString(R.string.supporter_status),
                getString(active
                        ? R.string.supporter_active
                        : R.string.supporter_inactive)));

        btnChangeStatus.setText(active
                ? R.string.supporter_deactivate
                : R.string.supporter_activate);

        btnChangeStatus.setEnabled(
                User.ROLE_SUPPORTER.equals(currentSupporter.getRole())
                        || User.ROLE_MANAGER.equals(currentSupporter.getRole()));
    }

    private void showStatusConfirmation() {

        if (currentSupporter == null) {
            return;
        }

        boolean newStatus = !currentSupporter.isActive();

        int messageResource = newStatus
                ? R.string.supporter_confirm_activate
                : R.string.supporter_confirm_deactivate;

        int successResource = newStatus
                ? R.string.supporter_activated_message
                : R.string.supporter_deactivated_message;

        new AlertDialog.Builder(this)
                .setTitle(R.string.supporter_confirm_title)
                .setMessage(messageResource)
                .setNegativeButton(R.string.supporter_cancel, null)
                .setPositiveButton(R.string.supporter_confirm,
                        (dialog, which) -> {
                            userDao.updateSupporterStatus(supporterId, newStatus);
                            Toast.makeText(this, successResource,
                                    Toast.LENGTH_SHORT).show();
                            loadSupporter();
                        })
                .show();
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty()
                ? getString(R.string.supporter_not_provided)
                : value;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}