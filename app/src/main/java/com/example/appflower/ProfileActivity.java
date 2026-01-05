package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ImageView backBtn = findViewById(R.id.back_btn);
        TextView editBtn = findViewById(R.id.edit_btn);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (editBtn != null) {
            editBtn.setOnClickListener(v -> {
                // Logic for editing profile can go here
            });
        }
    }
}