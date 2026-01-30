package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class SellerProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_profile);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton editProfileBtn = findViewById(R.id.edit_profile_btn);
        View logoutRow = findViewById(R.id.logout_row);
        
        // Bottom Nav Items
        View navHome = findViewById(R.id.nav_home);
        View navAdd = findViewById(R.id.nav_add);
        View navOrders = findViewById(R.id.nav_orders);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (editProfileBtn != null) {
            editProfileBtn.setOnClickListener(v -> {
                startActivity(new Intent(this, EditSellerProfileActivity.class));
            });
        }

        if (logoutRow != null) {
            logoutRow.setOnClickListener(v -> {
                // Clear session
                android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                prefs.edit().clear().apply();

                Intent intent = new Intent(SellerProfileActivity.this, RoleSelectionActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        // Footer Navigation
        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                startActivity(new Intent(this, SellerDashboardActivity.class));
                finish();
            });
        }

        if (navAdd != null) {
            navAdd.setOnClickListener(v -> {
                startActivity(new Intent(this, AddBouquetActivity.class));
                finish();
            });
        }

        if (navOrders != null) {
            navOrders.setOnClickListener(v -> {
                startActivity(new Intent(this, SellerOrdersActivity.class));
                finish();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchProfile();
    }

    private void fetchProfile() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        if (userId.isEmpty()) return;

        org.json.JSONObject postData = new org.json.JSONObject();
        try { postData.put("user_id", userId); } catch (Exception e) {}

        ApiClient.post("seller/get_profile.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject json = new org.json.JSONObject(response);
                        if ("success".equals(json.getString("status"))) {
                            org.json.JSONObject data = json.getJSONObject("data");
                            
                            android.widget.TextView nameTv = findViewById(R.id.profile_shop_name);
                            android.widget.TextView bioTv = findViewById(R.id.profile_shop_bio);
                            android.widget.TextView addrTv = findViewById(R.id.profile_address);
                            android.widget.TextView phTv = findViewById(R.id.profile_phone);
                            android.widget.TextView emTv = findViewById(R.id.profile_email);

                            if (nameTv != null) nameTv.setText(data.optString("shop_name", "Blossom & Bloom"));
                            if (bioTv != null) bioTv.setText(data.optString("owner_name", "Owner") + "'s Shop\nProfessional Florist");
                            if (addrTv != null) addrTv.setText(data.optString("address", "N/A"));
                            if (phTv != null) phTv.setText(data.optString("phone", "N/A"));
                            if (emTv != null) emTv.setText(data.optString("contact_email", "N/A"));
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                });
            }
            @Override
            public void onError(String error) {}
        });
    }
}