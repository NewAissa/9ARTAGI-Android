package com.ftf.artagi.view;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;

import java.io.File;

/** Full-screen video player. The view is built in Java code (no XML layout). */
public class VideoPlayerActivity extends AppCompatActivity {

    public static final String EXTRA_URI = "extra_uri";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        VideoView video = new VideoView(this);
        root.addView(video, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));

        setContentView(root);

        String source = getIntent().getStringExtra(EXTRA_URI);
        if (source == null) {
            finish();
            return;
        }
        MediaController controller = new MediaController(this);
        controller.setAnchorView(video);
        video.setMediaController(controller);
        video.setVideoURI(source.contains("://") ? Uri.parse(source) : Uri.fromFile(new File(source)));
        video.setOnPreparedListener(mp -> video.start());
        video.setOnErrorListener((mp, what, extra) -> {
            Toast.makeText(this, R.string.nf_video_error, Toast.LENGTH_LONG).show();
            finish();
            return true;
        });
    }
}