package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class ShopByOccasionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_by_occasion);

        ImageView backBtn = findViewById(R.id.back_btn);
        CardView birthdayCard = findViewById(R.id.occasion_birthday);
        CardView weddingCard = findViewById(R.id.occasion_wedding);
        CardView anniversaryCard = findViewById(R.id.occasion_anniversary);
        CardView sympathyCard = findViewById(R.id.occasion_sympathy);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        // Navigation from Occasion Screen to Specific Lists
        if (birthdayCard != null) {
            birthdayCard.setOnClickListener(v -> startActivity(new Intent(this, BirthdayFlowersActivity.class)));
        }

        if (weddingCard != null) {
            weddingCard.setOnClickListener(v -> startActivity(new Intent(this, WeddingListActivity.class)));
        }

        if (anniversaryCard != null) {
            anniversaryCard.setOnClickListener(v -> startActivity(new Intent(this, AnniversaryListActivity.class)));
        }

        if (sympathyCard != null) {
            sympathyCard.setOnClickListener(v -> startActivity(new Intent(this, sympathyListActivity.class)));
        }
    }
}