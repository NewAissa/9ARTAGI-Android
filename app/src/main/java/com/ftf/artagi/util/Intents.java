package com.ftf.artagi.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.ftf.artagi.R;

/** Implicit intents (share, calendar, maps). */
public final class Intents {

    private Intents() { }

    public static void shareText(Context context, String subject, String text) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, subject);
        send.putExtra(Intent.EXTRA_TEXT, text);
        startSafely(context, Intent.createChooser(send, context.getString(R.string.mx_share)));
    }

    public static void startSafely(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.mx_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}