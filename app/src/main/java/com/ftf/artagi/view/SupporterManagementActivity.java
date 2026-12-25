
package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.UserDao;
import com.ftf.artagi.model.User;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;
import com.ftf.artagi.util.WindowInsetsHelper;

import java.util.ArrayList;
import java.util.List;

public class SupporterManagementActivity extends AppCompatActivity
        implements SupporterAdapter.OnSupporterClickListener {

    private static final int PAGE_SIZE = 10;

    private UserDao userDao;
    private SupporterAdapter adapter;

    private EditText etSearch;
    private Spinner spinnerFilter;
    private RecyclerView recyclerSupporters;

    private TextView tvTotal;
    private TextView tvActive;
    private TextView tvInactive;
    private TextView tvEmpty;
    private TextView tvPageNumber;

    private Button btnPrevious;
    private Button btnNext;

    private int currentPage = 0;
    private String currentSearch = "";
    private String currentFilter = UserDao.FILTER_ALL;

    private int totalPages = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supporter_management);

        WindowInsetsHelper.apply(this);

        SessionManager session = new SessionManager(this);

        if (!session.isLoggedIn()
                || !User.ROLE_ADMIN.equals(session.getRole())) {
            Navigator.logoutToHome(this);
            finish();
            return;
        }

        userDao = new UserDao(this);

        initializeViews();
        setupRecyclerView();
        setupFilter();
        setupSearch();
        setupPagination();

        loadStatistics();
        loadSupporters();
    }

    private void initializeViews() {
        etSearch = findViewById(R.id.etSearchSupporters);
        spinnerFilter = findViewById(R.id.spinnerSupporterFilter);
        recyclerSupporters = findViewById(R.id.recyclerSupporters);

        tvTotal = findViewById(R.id.tvTotalSupporters);
        tvActive = findViewById(R.id.tvActiveSupporters);
        tvInactive = findViewById(R.id.tvInactiveSupporters);
        tvEmpty = findViewById(R.id.tvEmptySupporters);
        tvPageNumber = findViewById(R.id.tvPageNumber);

        btnPrevious = findViewById(R.id.btnPreviousPage);
        btnNext = findViewById(R.id.btnNextPage);
    }

    private void setupRecyclerView() {
        recyclerSupporters.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new SupporterAdapter(
                new ArrayList<>(),
                this
        );

        recyclerSupporters.setAdapter(adapter);
    }

    private void setupFilter() {
        String[] filters = {
                "All supporters",
                "Active",
                "Inactive"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filters
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerFilter.setAdapter(spinnerAdapter);

        spinnerFilter.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        if (position == 0) {
                            currentFilter = UserDao.FILTER_ALL;
                        } else if (position == 1) {
                            currentFilter = UserDao.FILTER_ACTIVE;
                        } else {
                            currentFilter = UserDao.FILTER_INACTIVE;
                        }

                        currentPage = 0;
                        loadStatistics();
                        loadSupporters();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent
                    ) {
                    }
                }
        );
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                currentSearch = s.toString().trim();
                currentPage = 0;
                loadSupporters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupPagination() {
        btnPrevious.setOnClickListener(v -> {
            if (currentPage > 0) {
                currentPage--;
                loadSupporters();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                loadSupporters();
            }
        });
    }

    private void loadStatistics() {
        int all = userDao.getSupporterCount(UserDao.FILTER_ALL);
        int active = userDao.getSupporterCount(UserDao.FILTER_ACTIVE);
        int inactive = userDao.getSupporterCount(UserDao.FILTER_INACTIVE);

        tvTotal.setText(String.valueOf(all));
        tvActive.setText(String.valueOf(active));
        tvInactive.setText(String.valueOf(inactive));
    }

    private void loadSupporters() {
        int offset = currentPage * PAGE_SIZE;

        List<User> supporters = userDao.getSupporters(
                currentSearch,
                currentFilter,
                PAGE_SIZE,
                offset
        );

        adapter.setSupporters(supporters);

        boolean isEmpty = supporters == null || supporters.isEmpty();

        tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerSupporters.setVisibility(
                isEmpty ? View.GONE : View.VISIBLE
        );

        int filteredCount = userDao.getSupporterCount(currentFilter);

        totalPages = Math.max(
                1,
                (int) Math.ceil(filteredCount / (double) PAGE_SIZE)
        );

        if (currentPage >= totalPages) {
            currentPage = totalPages - 1;

            if (currentPage < 0) {
                currentPage = 0;
            }

            if (!isEmpty) {
                loadSupporters();
                return;
            }
        }

        tvPageNumber.setText(
                "Page " + (currentPage + 1) + " of " + totalPages
        );

        btnPrevious.setEnabled(currentPage > 0);
        btnNext.setEnabled(currentPage < totalPages - 1);
    }

    @Override
    public void onSupporterClick(User supporter) {
        Intent intent = new Intent(
                this,
                SupporterProfileActivity.class
        );

        intent.putExtra("supporter_id", supporter.getId());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (userDao != null) {
            loadStatistics();
            loadSupporters();
        }
    }
}
