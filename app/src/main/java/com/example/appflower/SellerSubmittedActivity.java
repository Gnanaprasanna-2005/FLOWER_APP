package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SellerSubmittedActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_submitted);

        Button backToHomeBtn = findViewById(R.id.backToHomeBtn);
        TextView logoutText = findViewById(R.id.logoutText);

        backToHomeBtn.setOnClickListener(v -> {
            startActivity(new Intent(SellerSubmittedActivity.this, MainActivity.class));
            finishAffinity();
        });

        logoutText.setOnClickListener(v -> {
            startActivity(new Intent(SellerSubmittedActivity.this, LogoActivity.class));
            finishAffinity();
        });
    }
}