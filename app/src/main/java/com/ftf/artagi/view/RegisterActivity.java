package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.ftf.artagi.util.WindowInsetsHelper;
import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;
import com.ftf.artagi.controller.AuthController;
import com.ftf.artagi.util.SimpleTextWatcher;

/** Registration screen (XML layout). New accounts always get the Supporter role. */
public class RegisterActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etPassword;
    private EditText etConfirm;
    private TextView tvError;
    private AuthController auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        WindowInsetsHelper.apply(this);
        auth = new AuthController(this);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        tvError = findViewById(R.id.tvError);
        Button btnRegister = findViewById(R.id.btnRegisterSubmit);
        TextView tvGoLogin = findViewById(R.id.tvGoLogin);

        TextWatcher hideError = new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                tvError.setVisibility(View.GONE);
            }
        };
        EditText[] fields = {etName, etEmail, etPhone, etPassword, etConfirm};
        for (EditText f : fields) {
            f.addTextChangedListener(hideError);
        }

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvGoLogin.setOnClickListener(v -> goToLogin());
    }

    private void attemptRegister() {
        int error = auth.register(
                etName.getText().toString(),
                etEmail.getText().toString(),
                etPhone.getText().toString(),
                etPassword.getText().toString(),
                etConfirm.getText().toString());
        if (error != 0) {
            tvError.setText(error);
            tvError.setVisibility(View.VISIBLE);
            return;
        }
        Toast.makeText(this, R.string.msg_register_success, Toast.LENGTH_LONG).show();
        goToLogin();
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
