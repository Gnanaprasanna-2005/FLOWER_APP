package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class ConfirmationActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton viewOrderBtn = findViewById(R.id.view_order_btn);
        TextView backHomeBtn = findViewById(R.id.back_home_btn);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (viewOrderBtn != null) {
            viewOrderBtn.setText("TRACK MY REQUEST");
            viewOrderBtn.setOnClickListener(v -> {
                Intent intent = new Intent(ConfirmationActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }

        if (backHomeBtn != null) {
            backHomeBtn.setOnClickListener(v -> {
                Intent intent = new Intent(ConfirmationActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }
    }
}