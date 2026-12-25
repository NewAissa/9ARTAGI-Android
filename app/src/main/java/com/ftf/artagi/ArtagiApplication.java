
package com.ftf.artagi;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class ArtagiApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // English is the initial application language.
        // Previously selected languages are restored by AppCompat.
        if (AppCompatDelegate.getApplicationLocales().isEmpty()) {
            AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags("en")
            );
        }
    }
}
