package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ftf.artagi.R;
import com.ftf.artagi.controller.MatchController;
import com.ftf.artagi.model.Match;
import com.ftf.artagi.util.WindowInsetsHelper;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

/** Matches list with tabs: Upcoming / Results / All. */
public class MatchesActivity extends AppCompatActivity implements MatchAdapter.Listener {

    private MatchController controller;
    private MatchAdapter adapter;
    private TextView tvEmpty;
    private String filter = Match.STATUS_SCHEDULED;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);
        WindowInsetsHelper.apply(this);

        controller = new MatchController(this);

        ((TextView) findViewById(R.id.tvScreenTitle)).setText(R.string.mx_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        tvEmpty = findViewById(R.id.tvEmpty);
        tvEmpty.setText(R.string.mx_empty);

        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MatchAdapter(this, this);
        recycler.setAdapter(adapter);

        TabLayout tabs = findViewById(R.id.tabs);
        tabs.setVisibility(View.VISIBLE);
        tabs.addTab(tabs.newTab().setText(R.string.mx_tab_upcoming));
        tabs.addTab(tabs.newTab().setText(R.string.mx_tab_results));
        tabs.addTab(tabs.newTab().setText(R.string.mx_tab_all));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int p = tab.getPosition();
                filter = p == 0 ? Match.STATUS_SCHEDULED : (p == 1 ? Match.STATUS_PLAYED : null);
                refresh();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Match> list = controller.list(filter);
        adapter.setItems(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onOpen(Match match) {
        Intent i = new Intent(this, MatchDetailActivity.class);
        i.putExtra(MatchDetailActivity.EXTRA_ID, match.getId());
        startActivity(i);
    }
}