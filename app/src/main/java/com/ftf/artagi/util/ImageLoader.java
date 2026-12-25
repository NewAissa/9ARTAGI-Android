package com.ftf.artagi.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.File;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Small image loader: background decoding with sampling + memory cache. Works with content://, file:// and paths. */
public final class ImageLoader {

    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> CACHE =
            new LruCache<String, Bitmap>((int) (Runtime.getRuntime().maxMemory() / 1024 / 8)) {
                @Override
                protected int sizeOf(String key, Bitmap value) {
                    return value.getByteCount() / 1024;
                }
            };

    private ImageLoader() { }


    /** video = true shows a frame of the video. maxSizePx limits the decoded size. */
    public static void load(Context context, String source, boolean video, ImageView view, int maxSizePx) {
        view.setImageDrawable(null);
        if (source == null || source.isEmpty()) return;

        final String key = (video ? "v:" : "i:") + source + "@" + maxSizePx;
        view.setTag(key);
        Bitmap cached = CACHE.get(key);
        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }
        final Context app = context.getApplicationContext();
        POOL.execute(() -> {
            Bitmap bmp = video ? videoFrame(app, source) : decode(app, source, maxSizePx);
            if (bmp == null) return;
            CACHE.put(key, bmp);
            MAIN.post(() -> {
                if (key.equals(view.getTag())) view.setImageBitmap(bmp);
            });
        });
    }

    private static Uri toUri(String source) {
        return source.contains("://") ? Uri.parse(source) : Uri.fromFile(new File(source));
    }

    private static Bitmap decode(Context c, String source, int max) {
        try {
            Uri uri = toUri(source);
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;

            try (InputStream in = c.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, o);
            }
            int sample = 1;
            while (o.outWidth / (sample * 2) >= max && o.outHeight / (sample * 2) >= max) sample *= 2;
            o.inJustDecodeBounds = false;
            o.inSampleSize = sample;
            try (InputStream in = c.getContentResolver().openInputStream(uri)) {
                return BitmapFactory.decodeStream(in, null, o);
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static Bitmap videoFrame(Context c, String source) {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            if (source.contains("://")) r.setDataSource(c, Uri.parse(source));
            else r.setDataSource(source);
            return r.getFrameAtTime(1_000_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
        } catch (Exception e) {
            return null;
        } finally {
            try {
                r.release();
            } catch (Exception ignored) {
                // nothing to do
            }
        }
    }
}