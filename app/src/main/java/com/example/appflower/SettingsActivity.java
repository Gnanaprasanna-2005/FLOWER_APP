package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        ImageView backBtn = findViewById(R.id.back_btn);
        TextView doneBtn = findViewById(R.id.done_btn);
        Button logoutBtn = findViewById(R.id.logout_btn);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (doneBtn != null) {
            doneBtn.setOnClickListener(v -> finish());
        }

        if (logoutBtn != null) {
            logoutBtn.setOnClickListener(v -> {
                // Return to Role Selection on logout
                Intent intent = new Intent(SettingsActivity.this, RoleSelectionActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }
    }
}