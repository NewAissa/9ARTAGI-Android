package com.ftf.artagi.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.ftf.artagi.R;

import java.io.File;

/** Displays a profile photo clipped in a circle. The ImageView needs the background sq_bg_avatar. */
public final class Avatars {

    private Avatars() { }

    public static void show(ImageView view, String path) {
        float d = view.getResources().getDisplayMetrics().density;
        view.setClipToOutline(true);
        view.setOutlineProvider(ViewOutlineProvider.BACKGROUND);

        Bitmap bmp = null;
        if (path != null && !path.isEmpty() && new File(path).exists()) {
            bmp = BitmapFactory.decodeFile(path);
        }
        if (bmp != null) {
            int p = Math.round(3 * d);
            view.setPadding(p, p, p, p);
            view.setScaleType(ImageView.ScaleType.CENTER_CROP);
            view.setColorFilter(null);

            view.setImageBitmap(bmp);
        } else {
            int p = Math.round(view.getLayoutParams() != null && view.getLayoutParams().width > 0
                    ? view.getLayoutParams().width * 0.22f : 16 * d);
            view.setPadding(p, p, p, p);
            view.setScaleType(ImageView.ScaleType.FIT_CENTER);
            view.setImageResource(R.drawable.ic_user);
            view.setColorFilter(ContextCompat.getColor(view.getContext(), R.color.red));
        }
    }
}