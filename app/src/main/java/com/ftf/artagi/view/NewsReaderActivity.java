package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ftf.artagi.R;
import com.ftf.artagi.controller.NewsFeedController;
import com.ftf.artagi.model.NewsFeedItem;
import com.ftf.artagi.model.NewsFeedItem.Attachment;
import com.ftf.artagi.util.ImageLoader;
import com.ftf.artagi.util.Intents;
import com.ftf.artagi.util.WindowInsetsHelper;

import java.util.Date;
import java.util.List;

/** Full article: hero media, text, photo gallery, videos and share (implicit intent). */
public class NewsReaderActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_id";


    private ImageView ivHero;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NewsFeedController controller = new NewsFeedController(this);
        controller.load();
        NewsFeedItem n = controller.find(getIntent().getLongExtra(EXTRA_ID, -1));
        if (n == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_news_reader);
        WindowInsetsHelper.apply(this);

        ((TextView) findViewById(R.id.tvScreenTitle)).setText(R.string.nf_reader_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ((TextView) findViewById(R.id.tvCategory)).setText(NewsFeedItem.prettyCategory(n.getCategory()));
        ((TextView) findViewById(R.id.tvTitle)).setText(n.getTitle());
        ((TextView) findViewById(R.id.tvDate)).setText(
                DateFormat.getLongDateFormat(this).format(new Date(n.getPublishedAt())));
        ((TextView) findViewById(R.id.tvContent)).setText(n.getContent());

        List<Attachment> photos = n.byType(Attachment.IMAGE);
        List<Attachment> videos = n.byType(Attachment.VIDEO);
        setupHero(n, photos, videos);
        setupPhotos(photos);
        setupVideos(videos);

        findViewById(R.id.btnShare).setOnClickListener(v ->

                Intents.shareText(this, n.getTitle(), n.getTitle() + "\n\n" + n.getContent()
                        + "\n\n" + getString(R.string.app_name)));
    }

    private void setupHero(NewsFeedItem n, List<Attachment> photos, List<Attachment> videos) {
        View container = findViewById(R.id.heroContainer);
        ivHero = findViewById(R.id.ivHero);
        View play = findViewById(R.id.ivHeroPlay);
        if (photos.isEmpty() && videos.isEmpty()) return;

        container.setVisibility(View.VISIBLE);
        ImageLoader.load(this, n.getCoverUri(), n.isCoverVideo(), ivHero, 1080);
        if (n.isCoverVideo()) {
            play.setVisibility(View.VISIBLE);
            container.setOnClickListener(v -> playVideo(videos.get(0)));
        }
    }

    private void setupPhotos(List<Attachment> photos) {
        if (photos.size() < 2) return;
        findViewById(R.id.tvLabelPhotos).setVisibility(View.VISIBLE);
        RecyclerView rv = findViewById(R.id.rvPhotos);
        rv.setVisibility(View.VISIBLE);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        // Tapping a photo shows it in the hero area
        rv.setAdapter(new PhotoAdapter(photos, uri -> ImageLoader.load(this, uri, false, ivHero, 1080)));
    }

    private void setupVideos(List<Attachment> videos) {
        if (videos.isEmpty()) return;
        findViewById(R.id.tvLabelVideos).setVisibility(View.VISIBLE);
        LinearLayout container = findViewById(R.id.videoContainer);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Attachment video : videos) {
            View row = inflater.inflate(R.layout.item_news_video, container, false);
            ImageLoader.load(this, video.uri, true, row.findViewById(R.id.ivVideoThumb), 700);
            ((TextView) row.findViewById(R.id.tvVideoName)).setText(video.name);
            row.setOnClickListener(v -> playVideo(video));
            container.addView(row);
        }
    }

    private void playVideo(Attachment video) {
        Intent i = new Intent(this, VideoPlayerActivity.class);
        i.putExtra(VideoPlayerActivity.EXTRA_URI, video.uri);
        startActivity(i);
    }

    /** Horizontal gallery of photos. */
    // Photo click listener
    private interface OnPhoto {
        void onPhoto(String uri);
    }

    // Horizontal gallery of photos
    private class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.VH> {

        private final List<Attachment> photos;
        private final OnPhoto listener;

        PhotoAdapter(List<Attachment> photos, OnPhoto listener) {
            this.photos = photos;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(
                    LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.item_news_photo, parent, false)
            );
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            String uri = photos.get(position).uri;

            ImageLoader.load(
                    NewsReaderActivity.this,
                    uri,
                    false,
                    h.iv,
                    400
            );

            h.itemView.setOnClickListener(v -> listener.onPhoto(uri));
        }

        @Override
        public int getItemCount() {
            return photos.size();
        }

        class VH extends RecyclerView.ViewHolder {

            final ImageView iv;

            VH(@NonNull View v) {
                super(v);
                iv = v.findViewById(R.id.ivPhoto);
            }
        }
    }
}