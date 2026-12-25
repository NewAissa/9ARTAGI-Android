package com.ftf.artagi.view;
import com.ftf.artagi.util.WindowInsetsHelper;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.controller.AuthController;
import com.ftf.artagi.model.User;
import com.ftf.artagi.util.Navigator;
import com.ftf.artagi.util.SessionManager;
import com.ftf.artagi.util.SimpleTextWatcher;

/** Login screen (XML layout). Opens the dashboard that matches the user's role. */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private TextView tvError;
    private AuthController auth;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        WindowInsetsHelper.apply(this);
        auth = new AuthController(this);
        session = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        Button btnLogin = findViewById(R.id.btnLoginSubmit);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);

        // Hide the error message as soon as the user types again
        TextWatcher hideError = new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                tvError.setVisibility(View.GONE);
            }
        };
        etEmail.addTextChangedListener(hideError);
        etPassword.addTextChangedListener(hideError);

        btnLogin.setOnClickListener(v -> attemptLogin());
        // Explicit intent to the register screen
        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString();
        String password = etPassword.getText().toString();

        if (email.trim().isEmpty() || password.isEmpty()) {
            showError(R.string.err_fields_empty);
            return;
        }
        User user = auth.login(email, password);
        if (user == null) {
            showError(R.string.err_login_failed);
            return;
        }
        session.save(user);
        Intent intent = Navigator.dashboardFor(this, user.getRole());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showError(int messageRes) {
        tvError.setText(messageRes);
        tvError.setVisibility(View.VISIBLE);
    }
}
