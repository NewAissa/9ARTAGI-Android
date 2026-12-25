package com.ftf.artagi.util;

import android.net.Uri;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

/** Gallery picker. Create it in onCreate, then call pick(...) when the user taps "Choose photo". */
public class PhotoPicker {

    public interface OnPicked {
        void onPicked(String savedPath);
    }

    private final ComponentActivity activity;
    private final ActivityResultLauncher<String> launcher;
    private OnPicked pending;

    public PhotoPicker(ComponentActivity activity) {
        this.activity = activity;
        this.launcher = activity.registerForActivityResult(
                new ActivityResultContracts.GetContent(), (Uri uri) -> {
                    OnPicked callback = pending;
                    pending = null;
                    if (uri == null || callback == null) return;
                    String path = AvatarStore.save(activity, uri);
                    if (path != null) callback.onPicked(path);
                });
    }

    public void pick(OnPicked callback) {
        pending = callback;
        launcher.launch("image/*");
    }
}