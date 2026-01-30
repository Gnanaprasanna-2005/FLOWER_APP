package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TermsOfServiceActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms_of_service);

        ImageView backBtn = findViewById(R.id.back_btn);
        TextView titleTv = findViewById(R.id.activity_title);

        String type = getIntent().getStringExtra("TYPE");
        if ("PRIVACY_POLICY".equals(type)) {
            if (titleTv != null) titleTv.setText("Privacy Policy");
        } else {
            if (titleTv != null) titleTv.setText("Terms of Service");
        }

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }
    }
}