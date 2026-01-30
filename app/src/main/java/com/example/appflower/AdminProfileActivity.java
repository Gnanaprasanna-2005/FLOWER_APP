package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class AdminProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);


        View changePasswordRow = findViewById(R.id.change_password_row);
        AppCompatButton logoutBtn = findViewById(R.id.logout_btn);

        // Footer navigation items
        View navDash = findViewById(R.id.nav_dash);
        View navSellers = findViewById(R.id.nav_sellers);
        View navOrders = findViewById(R.id.nav_orders);



        if (changePasswordRow != null) {
            changePasswordRow.setOnClickListener(v -> {
                startActivity(new Intent(this, ChangePasswordActivity.class));
            });
        }

        if (logoutBtn != null) {
            logoutBtn.setOnClickListener(v -> {
                // Clear session
                android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                prefs.edit().clear().apply();

                Intent intent = new Intent(AdminProfileActivity.this, RoleSelectionActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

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

        if (navOrders != null) {
            navOrders.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminOrdersActivity.class));
                finish();
            });
        }
    }
}