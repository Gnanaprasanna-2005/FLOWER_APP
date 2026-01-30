package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class LogoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check for existing session
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        String role = prefs.getString("role", "");

        if (!userId.isEmpty() && !role.isEmpty()) {
            Intent intent;
            if ("Admin".equalsIgnoreCase(role)) {
                intent = new Intent(this, AdminDashboardActivity.class);
            } else if ("Seller".equalsIgnoreCase(role)) {
                intent = new Intent(this, SellerDashboardActivity.class);
            } else {
                intent = new Intent(this, MainActivity.class);
            }
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.logofile);

        Button startOrder = findViewById(R.id.startOrderBtn);
        if (startOrder != null) {
            startOrder.setOnClickListener(v -> {
                Intent intent = new Intent(LogoActivity.this, intro.class);
                startActivity(intent);
            });
        }
    }
}