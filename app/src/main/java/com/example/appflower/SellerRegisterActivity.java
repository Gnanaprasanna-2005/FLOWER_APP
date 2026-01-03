package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class SellerRegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_register);

        ImageView backBtn = findViewById(R.id.backBtn);
        Button submitBtn = findViewById(R.id.submitBtn);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (submitBtn != null) {
            submitBtn.setOnClickListener(v -> {
                Intent intent = new Intent(SellerRegisterActivity.this, SellerSubmittedActivity.class);
                startActivity(intent);
            });
        }
    }
}