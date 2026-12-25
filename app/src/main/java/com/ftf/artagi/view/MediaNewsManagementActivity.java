
package com.ftf.artagi.view;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import com.ftf.artagi.util.WindowInsetsHelper;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.NewsDbHelper;
import com.ftf.artagi.model.NewsPost;
import com.ftf.artagi.model.NewsMedia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MediaNewsManagementActivity extends AppCompatActivity {

    private static final int PICK_IMAGES = 101;
    private static final int PICK_DOCUMENTS = 102;
    private static final int PICK_VIDEO = 103;

    private static final long MAX_VIDEO_DURATION = 60;

    private NewsDbHelper database;

    private LinearLayout newsContainer;
    private EditText etSearch;
    private TextView tvNewsCount;
    private RadioGroup filters;

    private final List<Uri> pendingMedia = new ArrayList<>();
    private final List<String> pendingTypes = new ArrayList<>();
    private final List<String> pendingNames = new ArrayList<>();
    private final List<Long> pendingDurations = new ArrayList<>();

    private long editingPostId = -1;
    private String currentFilter = "All";

    private EditText titleInput;
    private EditText contentInput;
    private Spinner statusSpinner;
    private TextView mediaCount;
    private LinearLayout mediaPreview;

    private static final String[] STATUSES = {
            "Draft", "Published", "Archived"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_media_news);
        WindowInsetsHelper.apply(this);
        database = new NewsDbHelper(this);

        newsContainer = findViewById(R.id.newsContainer);
        etSearch = findViewById(R.id.etNewsSearch);
        tvNewsCount = findViewById(R.id.tvNewsCount);
        filters = findViewById(R.id.rgNewsFilters);

        findViewById(R.id.btnCreateNews)
                .setOnClickListener(v -> showEditor(null));

        etSearch.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                loadPublications();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        filters.setOnCheckedChangeListener((group, checkedId) -> {

            if (checkedId == R.id.filterDraft) {
                currentFilter = "Draft";
            } else if (checkedId == R.id.filterPublished) {
                currentFilter = "Published";
            } else if (checkedId == R.id.filterArchived) {
                currentFilter = "Archived";
            } else {
                currentFilter = "All";
            }

            loadPublications();
        });

        loadPublications();
    }

    private void loadPublications() {

        newsContainer.removeAllViews();

        List<NewsPost> posts = database.getAllPosts();

        String query = etSearch.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        int displayed = 0;

        for (NewsPost post : posts) {

            if (!currentFilter.equals("All")
                    && !currentFilter.equals(post.getStatus())) {
                continue;
            }

            if (!post.getTitle().toLowerCase(Locale.ROOT).contains(query)
                    && !post.getContent().toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }

            addPublicationCard(post);
            displayed++;
        }

        tvNewsCount.setText(displayed + " publications");

        if (displayed == 0) {

            TextView empty = new TextView(this);
            empty.setText("No publications found.\nCreate your first publication.");
            empty.setTextColor(Color.GRAY);
            empty.setTextSize(14);
            empty.setGravity(android.view.Gravity.CENTER);
            empty.setPadding(20, 70, 20, 70);

            newsContainer.addView(empty);
        }
    }

    private void addPublicationCard(NewsPost post) {

        View card = LayoutInflater.from(this)
                .inflate(R.layout.item_news_post, newsContainer, false);

        TextView status = card.findViewById(R.id.tvPostStatus);
        TextView date = card.findViewById(R.id.tvPostDate);
        TextView title = card.findViewById(R.id.tvPostTitle);
        TextView content = card.findViewById(R.id.tvPostContent);
        TextView media = card.findViewById(R.id.tvPostMedia);

        Button edit = card.findViewById(R.id.btnEditPost);
        Button delete = card.findViewById(R.id.btnDeletePost);

        status.setText(post.getStatus().toUpperCase(Locale.ROOT));

        if ("Published".equals(post.getStatus())) {
            status.setTextColor(Color.parseColor("#C90020"));
        } else if ("Archived".equals(post.getStatus())) {
            status.setTextColor(Color.BLACK);
        } else {
            status.setTextColor(Color.parseColor("#916E5F"));
        }

        java.text.SimpleDateFormat formatter =
                new java.text.SimpleDateFormat(
                        "dd MMM yyyy", Locale.ENGLISH
                );

        date.setText(formatter.format(
                new java.util.Date(post.getUpdatedAt())
        ).toUpperCase(Locale.ROOT));

        title.setText(post.getTitle());
        content.setText(post.getContent());

        List<NewsMedia> attachments =
                database.getMediaForPost(post.getId());

        media.setText(attachments.size() + " attachments");

        edit.setOnClickListener(v -> showEditor(post));

        delete.setOnClickListener(v -> confirmDelete(post));

        card.setOnClickListener(v -> showPublicationDetails(post));

        newsContainer.addView(card);
    }

    private void showEditor(@Nullable NewsPost existing) {

        boolean editing = existing != null;

        editingPostId = editing ? existing.getId() : -1;

        pendingMedia.clear();
        pendingTypes.clear();
        pendingNames.clear();
        pendingDurations.clear();

        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_news_editor, null);

        titleInput = view.findViewById(R.id.etPostTitle);
        contentInput = view.findViewById(R.id.etPostContent);
        statusSpinner = view.findViewById(R.id.spPostStatus);
        mediaCount = view.findViewById(R.id.tvMediaCount);
        mediaPreview = view.findViewById(R.id.mediaPreviewContainer);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                STATUSES
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        statusSpinner.setAdapter(adapter);

        if (editing) {

            titleInput.setText(existing.getTitle());
            contentInput.setText(existing.getContent());

            statusSpinner.setSelection(
                    adapter.getPosition(existing.getStatus())
            );

            List<NewsMedia> existingMedia =
                    database.getMediaForPost(existing.getId());

            mediaCount.setText(
                    existingMedia.size() + " existing attachments"
            );

            for (NewsMedia item : existingMedia) {
                addPreview(item.getDisplayName(),
                        item.getMimeType(), null);
            }
        }

        view.findViewById(R.id.btnAddImages)
                .setOnClickListener(v -> pickImages());

        view.findViewById(R.id.btnAddDocuments)
                .setOnClickListener(v -> pickDocuments());

        view.findViewById(R.id.btnAddVideo)
                .setOnClickListener(v -> pickVideo());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(editing ? "EDIT PUBLICATION" : "NEW PUBLICATION")
                .setView(view)
                .setPositiveButton(editing ? "UPDATE" : "SAVE", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(Color.parseColor("#C90020"));

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(Color.BLACK);

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> savePublication(dialog));
        });

        dialog.show();
    }

    private void savePublication(AlertDialog dialog) {

        String title = titleInput.getText().toString().trim();
        String content = contentInput.getText().toString().trim();
        String status = statusSpinner.getSelectedItem().toString();

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this,
                    "Title and content are required.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (editingPostId == -1) {

            long postId = database.insertPost(title, content, status);

            if (postId <= 0) {
                showError("Unable to create publication.");
                return;
            }

            savePendingMedia(postId);

        } else {

            int result = database.updatePost(
                    editingPostId, title, content, status
            );

            if (result <= 0) {
                showError("Unable to update publication.");
                return;
            }

            savePendingMedia(editingPostId);
        }

        dialog.dismiss();
        loadPublications();

        Toast.makeText(this,
                "Publication saved successfully.",
                Toast.LENGTH_SHORT).show();
    }

    private void savePendingMedia(long postId) {

        for (int i = 0; i < pendingMedia.size(); i++) {

            database.insertMedia(
                    postId,
                    pendingMedia.get(i).toString(),
                    pendingTypes.get(i),
                    pendingNames.get(i),
                    pendingDurations.get(i),
                    i
            );
        }
    }

    // IMAGE PICKER — MULTIPLE IMAGES

    private void pickImages() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(intent, PICK_IMAGES);
    }

    // DOCUMENT PICKER

    private void pickDocuments() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(intent, PICK_DOCUMENTS);
    }

    // VIDEO PICKER

    private void pickVideo() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("video/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(intent, PICK_VIDEO);
    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != Activity.RESULT_OK || data == null) {
            return;
        }

        if (requestCode == PICK_IMAGES
                || requestCode == PICK_DOCUMENTS) {

            ClipData clip = data.getClipData();

            if (clip != null) {

                for (int i = 0; i < clip.getItemCount(); i++) {
                    processSelectedMedia(
                            clip.getItemAt(i).getUri(),
                            requestCode
                    );
                }

            } else if (data.getData() != null) {

                processSelectedMedia(data.getData(), requestCode);
            }

        } else if (requestCode == PICK_VIDEO
                && data.getData() != null) {

            processSelectedMedia(data.getData(), requestCode);
        }
    }

    private void processSelectedMedia(Uri uri, int requestCode) {

        String mimeType = getContentResolver().getType(uri);

        if (mimeType == null) {
            showError("Unsupported file type.");
            return;
        }

        if (requestCode == PICK_IMAGES
                && !mimeType.startsWith("image/")) {
            showError("Please select an image.");
            return;
        }

        if (requestCode == PICK_DOCUMENTS
                && (mimeType.startsWith("image/")
                || mimeType.startsWith("video/"))) {
            showError("Please select a document.");
            return;
        }

        if (requestCode == PICK_VIDEO
                && !mimeType.startsWith("video/")) {
            showError("Please select a video.");
            return;
        }

        if (requestCode == PICK_VIDEO) {

            if (hasPendingVideo()) {
                showError("Only one video is allowed per publication.");
                return;
            }

            long duration = getVideoDuration(uri);

            if (duration < 0) {
                showError("Unable to read video duration.");
                return;
            }

            if (duration > MAX_VIDEO_DURATION) {
                showError("Video must not exceed 60 seconds.");
                return;
            }

            addMedia(uri, mimeType, duration);

        } else {
            addMedia(uri, mimeType, 0);
        }
    }

    private boolean hasPendingVideo() {

        for (String type : pendingTypes) {
            if (type != null && type.startsWith("video/")) {
                return true;
            }
        }

        return false;
    }

    private long getVideoDuration(Uri uri) {

        MediaMetadataRetriever retriever =
                new MediaMetadataRetriever();

        try {

            retriever.setDataSource(this, uri);

            String duration = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION
            );

            if (duration == null) {
                return -1;
            }

            long milliseconds = Long.parseLong(duration);

            return (milliseconds + 999) / 1000;

        } catch (Exception e) {

            return -1;

        } finally {

            try {
                retriever.release();
            } catch (Exception ignored) {
            }
        }
    }

    private void addMedia(Uri uri, String mimeType, long duration) {

        if (pendingMedia.contains(uri)) {
            return;
        }

        try {

            getContentResolver().takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );

        } catch (SecurityException ignored) {
            // Some document providers do not support persistable grants.
        }

        String name = getFileName(uri);

        pendingMedia.add(uri);
        pendingTypes.add(mimeType);
        pendingNames.add(name);
        pendingDurations.add(duration);

        addPreview(name, mimeType, duration);

        mediaCount.setText(
                pendingMedia.size() + " new attachments selected"
        );
    }

    private String getFileName(Uri uri) {

        String result = "Media file";

        try (Cursor cursor = getContentResolver().query(
                uri,
                null,
                null,
                null,
                null
        )) {

            if (cursor != null && cursor.moveToFirst()) {

                int index = cursor.getColumnIndex(
                        android.provider.OpenableColumns.DISPLAY_NAME
                );

                if (index >= 0) {
                    result = cursor.getString(index);
                }
            }

        } catch (Exception ignored) {
        }

        return result;
    }

    private void addPreview(String name, String mimeType, Long duration) {

        TextView preview = new TextView(this);

        String type = "DOCUMENT";

        if (mimeType != null) {
            if (mimeType.startsWith("image/")) {
                type = "IMAGE";
            } else if (mimeType.startsWith("video/")) {
                type = "VIDEO";
            } else if (mimeType.equals("application/pdf")) {
                type = "PDF";
            }
        }

        String details = type + "  •  " + name;

        if (duration != null && duration > 0) {
            details += "  •  " + duration + " sec";
        }

        preview.setText(details);
        preview.setTextColor(Color.BLACK);
        preview.setTextSize(12);
        preview.setPadding(12, 12, 12, 12);
        preview.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = 8;

        mediaPreview.addView(preview, params);
    }

    private void showPublicationDetails(NewsPost post) {

        List<NewsMedia> media =
                database.getMediaForPost(post.getId());

        StringBuilder details = new StringBuilder();

        details.append(post.getContent());
        details.append("\n\nSTATUS: ").append(post.getStatus());
        details.append("\n\nATTACHMENTS: ").append(media.size());

        for (NewsMedia item : media) {
            details.append("\n• ").append(item.getDisplayName());
        }

        new AlertDialog.Builder(this)
                .setTitle(post.getTitle())
                .setMessage(details.toString())
                .setPositiveButton("CLOSE", null)
                .show();
    }

    private void confirmDelete(NewsPost post) {

        new AlertDialog.Builder(this)
                .setTitle("DELETE PUBLICATION")
                .setMessage(
                        "Delete \"" + post.getTitle()
                                + "\" and its attachment records?"
                )
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("DELETE", (dialog, which) -> {

                    int result = database.deletePost(post.getId());

                    if (result > 0) {
                        loadPublications();

                        Toast.makeText(this,
                                "Publication deleted.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showError(String message) {

        new AlertDialog.Builder(this)
                .setTitle("9ARTAGI")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (database != null) {
            database.close();
        }
    }
}
