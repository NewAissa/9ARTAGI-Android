package com.ftf.artagi.util;

import android.app.Activity;
import android.content.Intent;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.ftf.artagi.R;
import com.ftf.artagi.view.LoginActivity;
import com.ftf.artagi.view.RegisterActivity;

/** Asks a visitor to log in before using a protected feature. */
public final class LoginGate {

    private LoginGate() { }

    public static void show(Activity activity, @StringRes int featureTitle) {

        new AlertDialog.Builder(activity)
                .setTitle(R.string.login_required_title)
                .setMessage(activity.getString(
                        R.string.login_required_message,
                        activity.getString(featureTitle)))
                .setPositiveButton(R.string.btn_login, (d, w) ->
                        activity.startActivity(new Intent(activity, LoginActivity.class)))
                .setNeutralButton(R.string.btn_register, (d, w) ->
                        activity.startActivity(new Intent(activity, RegisterActivity.class)))
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }
}
