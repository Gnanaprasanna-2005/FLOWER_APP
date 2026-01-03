package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Standard Navigation items
        View searchBar = findViewById(R.id.search_bar);
        View settingsNav = findViewById(R.id.settings_nav_item);
        View showAll = findViewById(R.id.view_all_categories);
        
        // Bottom Nav Items
        View categoriesNavItem = findViewById(R.id.categories_nav_item);
        
        // Category Icons
        View catRoses = findViewById(R.id.cat_roses);
        View catSeasonal = findViewById(R.id.cat_seasonal);
        View catHamper = findViewById(R.id.cat_hamper);
        View catWedding = findViewById(R.id.cat_wedding);

        // Product Cards
        View productRedRoses = findViewById(R.id.product_red_roses);
        View productOrchids = findViewById(R.id.product_orchids);

        // --- NAVIGATION LOGIC ---

        if (searchBar != null) {
            searchBar.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SearchActivity.class)));
        }

        if (settingsNav != null) {
            settingsNav.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
        }

        // Navigation to ShopByOccasionActivity from "Show All" or Categories Footer
        if (showAll != null) {
            showAll.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }

        if (categoriesNavItem != null) {
            categoriesNavItem.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }

        // Category Icon Navigation
        if (catRoses != null) {
            catRoses.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }
        if (catSeasonal != null) {
            catSeasonal.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }
        if (catHamper != null) {
            catHamper.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }
        if (catWedding != null) {
            catWedding.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, WeddingListActivity.class)));
        }

        // Product Details Navigation
        if (productRedRoses != null) {
            productRedRoses.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProductDetailsActivity.class)));
        }

        if (productOrchids != null) {
            productOrchids.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, OrchidDetailsActivity.class)));
        }
    }
}