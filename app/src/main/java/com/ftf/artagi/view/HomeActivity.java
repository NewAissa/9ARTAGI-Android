package com.ftf.artagi.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import com.ftf.artagi.util.WindowInsetsHelper;
import androidx.appcompat.app.AppCompatActivity;

import com.ftf.artagi.R;

/** Home page (XML layout): explicit intents to Login, Register and visitor mode. */
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        WindowInsetsHelper.apply(this);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);
        Button btnVisitor = findViewById(R.id.btnVisitor);

        btnLogin.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, LoginActivity.class)));
        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, RegisterActivity.class)));
        btnVisitor.setOnClickListener(v ->
                startActivity(new Intent(this, VisitorHomeActivity.class)));
    }
}
