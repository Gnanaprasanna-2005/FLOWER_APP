package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Button createAccountBtn = findViewById(R.id.createAccountBtn);
        TextView alreadyRegistered = findViewById(R.id.alreadyRegistered);

        createAccountBtn.setOnClickListener(v -> {
            // Handle registration logic
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
        });

        alreadyRegistered.setOnClickListener(v -> {
            finish(); // Go back to login
        });
    }
}