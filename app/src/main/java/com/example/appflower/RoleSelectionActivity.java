package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RoleSelectionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        Button loginAsBuyer = findViewById(R.id.loginAsBuyerBtn);
        Button loginAsSeller = findViewById(R.id.loginAsSellerBtn);
        TextView loginAsAdmin = findViewById(R.id.loginAsAdminBtn);

        loginAsBuyer.setOnClickListener(v -> {
            Intent intent = new Intent(RoleSelectionActivity.this, LoginActivity.class);
            intent.putExtra("ROLE", "Buyer");
            startActivity(intent);
        });

        loginAsSeller.setOnClickListener(v -> {
            Intent intent = new Intent(RoleSelectionActivity.this, LoginActivity.class);
            intent.putExtra("ROLE", "Seller");
            startActivity(intent);
        });

        if (loginAsAdmin != null) {
            loginAsAdmin.setOnClickListener(v -> {
                Intent intent = new Intent(RoleSelectionActivity.this, LoginActivity.class);
                intent.putExtra("ROLE", "Admin");
                startActivity(intent);
            });
        }
    }
}