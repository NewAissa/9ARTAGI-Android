package com.ftf.artagi.util;

import android.app.Activity;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.ftf.artagi.R;

import java.util.Locale;

/** App language switch: English, French, Arabic. Saved by AndroidX. */
public final class LocaleHelper {

    private static final String[] CODES = {"en", "fr", "ar"};
    private static final String[] NAMES = {"English", "Français", "العربية"};

    private LocaleHelper() { }

    public static String currentCode() {
        LocaleListCompat applied = AppCompatDelegate.getApplicationLocales();
        Locale locale = applied.isEmpty() ? Locale.getDefault() : applied.get(0);
        String lang = locale == null ? "en" : locale.getLanguage();
        return "fr".equals(lang) || "ar".equals(lang) ? lang : "en";
    }

    public static String currentName() {
        return NAMES[indexOf(currentCode())];
    }

    public static void showPicker(Activity activity) {

        int checked = indexOf(currentCode());

        new AlertDialog.Builder(activity)
                .setTitle(R.string.language_title)
                .setSingleChoiceItems(NAMES, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which != checked) {
                        // Every open screen is recreated in the new language.
                        AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags(CODES[which]));
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private static int indexOf(String code) {
        for (int i = 0; i < CODES.length; i++) {
            if (CODES[i].equals(code)) {
                return i;
            }
        }
        return 0;
    }
}