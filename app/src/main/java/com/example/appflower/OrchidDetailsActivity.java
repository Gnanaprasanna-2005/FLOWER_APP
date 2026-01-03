package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OrchidDetailsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orchid_details);

        ImageView backBtn = findViewById(R.id.back_btn);
        TextView strikePrice = findViewById(R.id.orchid_strike_price);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (strikePrice != null) {
            strikePrice.setPaintFlags(strikePrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        }
    }
}