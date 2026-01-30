package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class EditSellerProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_seller_profile);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton saveBtn = findViewById(R.id.save_btn);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (saveBtn != null) {
            saveBtn.setOnClickListener(v -> {
                // Logic to save changes would go here
                finish();
            });
        }
    }
}