package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class ChangePasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton updateBtn = findViewById(R.id.update_btn);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (updateBtn != null) {
            updateBtn.setOnClickListener(v -> {
                // Logic to update password would go here
                finish(); // For now, just return to previous screen
            });
        }
    }
}