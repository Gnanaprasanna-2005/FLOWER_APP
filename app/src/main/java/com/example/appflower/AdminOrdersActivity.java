package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class AdminOrdersActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);

        View navDash = findViewById(R.id.nav_dash);
        View navSellers = findViewById(R.id.nav_sellers);
        View navSettings = findViewById(R.id.nav_settings);



        // Footer Navigation
        if (navDash != null) {
            navDash.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminDashboardActivity.class));
                finish();
            });
        }

        if (navSellers != null) {
            navSellers.setOnClickListener(v -> {
                startActivity(new Intent(this, ManageSellersActivity.class));
                finish();
            });
        }

        if (navSettings != null) {
            navSettings.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminProfileActivity.class));
            });
        }
    }
}