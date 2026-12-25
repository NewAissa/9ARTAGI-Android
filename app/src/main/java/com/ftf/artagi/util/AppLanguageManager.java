
package com.ftf.artagi.util;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public final class AppLanguageManager {

    private AppLanguageManager() {}

    public static void changeLanguage(String languageCode) {
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(languageCode)
        );
    }

    public static String getCurrentLanguage() {
        String tags = AppCompatDelegate
                .getApplicationLocales()
                .toLanguageTags();

        if (tags == null || tags.isEmpty()) {
            return "en";
        }

        return tags.split(",")[0].split("-")[0];
    }
}
