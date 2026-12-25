package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ftf.artagi.R;
import com.ftf.artagi.controller.NewsFeedController;
import com.ftf.artagi.model.NewsFeedItem;
import com.ftf.artagi.util.WindowInsetsHelper;

import java.util.ArrayList;
import java.util.List;

/** News feed with category chips (All + categories found in the news). */
public class NewsFeedActivity extends AppCompatActivity implements NewsFeedAdapter.Listener {

    private NewsFeedController controller;
    private NewsFeedAdapter adapter;
    private LinearLayout chipRow;
    private View tvEmpty;
    private final List<String> chipKeys = new ArrayList<>();
    private final List<TextView> chips = new ArrayList<>();
    /** null = All. */
    private String selected = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news_feed);
        WindowInsetsHelper.apply(this);
        controller = new NewsFeedController(this);

        ((TextView) findViewById(R.id.tvScreenTitle)).setText(R.string.nf_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        chipRow = findViewById(R.id.chipRow);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NewsFeedAdapter(this, this);
        recycler.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        controller.load();
        buildChips();
        refresh();
    }

    private void buildChips() {
        chipRow.removeAllViews();
        chipKeys.clear();
        chips.clear();
        addChip(getString(R.string.nf_all), null);

        for (String c : controller.categories()) {
            addChip(NewsFeedItem.prettyCategory(c), c);
        }
        updateChips();
    }

    private void addChip(String label, String key) {
        float d = getResources().getDisplayMetrics().density;
        TextView chip = new TextView(this);
        chip.setText(label);
        chip.setTextSize(14);
        chip.setPadding((int) (18 * d), (int) (9 * d), (int) (18 * d), (int) (9 * d));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd((int) (8 * d));
        chip.setLayoutParams(lp);
        chip.setOnClickListener(v -> {
            selected = key;
            updateChips();
            refresh();
        });
        chipKeys.add(key);
        chips.add(chip);
        chipRow.addView(chip);
    }

    private void updateChips() {
        for (int i = 0; i < chips.size(); i++) {
            String key = chipKeys.get(i);
            boolean on = key == null ? selected == null : key.equals(selected);
            TextView chip = chips.get(i);
            chip.setBackgroundResource(on ? R.drawable.nf_bg_chip_on : R.drawable.nf_bg_chip);

            chip.setTextColor(ContextCompat.getColor(this, on ? R.color.red_dark : R.color.black));
        }
    }

    private void refresh() {
        List<NewsFeedItem> list = controller.items(selected);
        adapter.setItems(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onOpen(NewsFeedItem item) {
        Intent i = new Intent(this, NewsReaderActivity.class);
        i.putExtra(NewsReaderActivity.EXTRA_ID, item.getId());
        startActivity(i);
    }
}