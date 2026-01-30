package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class AdminDashboardActivity extends AppCompatActivity {
    private TextView tvTotalUsers, tvTotalSellers, tvRevenue, tvAcceptedOrders, tvPendingSellers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        tvTotalUsers = findViewById(R.id.tv_total_users);
        tvTotalSellers = findViewById(R.id.tv_total_sellers);
        tvRevenue = findViewById(R.id.tv_revenue);
        tvAcceptedOrders = findViewById(R.id.tv_accepted_orders);
        tvPendingSellers = findViewById(R.id.tv_pending_sellers);

        fetchStats();

        // Navigation
        findViewById(R.id.manage_sellers_btn).setOnClickListener(v -> startActivity(new Intent(this, ManageSellersActivity.class)));
        findViewById(R.id.pending_requests_card).setOnClickListener(v -> startActivity(new Intent(this, ManageSellersActivity.class)));
        findViewById(R.id.view_orders_btn).setOnClickListener(v -> startActivity(new Intent(this, AdminOrdersActivity.class)));
        findViewById(R.id.total_users_card).setOnClickListener(v -> startActivity(new Intent(this, TotalUsersActivity.class)));
        
        findViewById(R.id.logout_btn).setOnClickListener(v -> {
            getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();
            Intent intent = new Intent(this, RoleSelectionActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Footer Nav
        findViewById(R.id.nav_sellers).setOnClickListener(v -> startActivity(new Intent(this, ManageSellersActivity.class)));
        findViewById(R.id.nav_orders).setOnClickListener(v -> startActivity(new Intent(this, AdminOrdersActivity.class)));
        findViewById(R.id.nav_settings).setOnClickListener(v -> startActivity(new Intent(this, AdminProfileActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchStats();
    }

    private void fetchStats() {
        ApiClient.get("admin/get_stats.php", new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject stats = new org.json.JSONObject(response);
                        if (tvRevenue != null) tvRevenue.setText("₹" + stats.optString("revenue", "0"));
                        
                        org.json.JSONObject users = stats.optJSONObject("users");
                        if (users != null) {
                            int buyers = users.optInt("User", 0);
                            int admins = users.optInt("Admin", 0);
                            int sellers = users.optInt("Seller", 0);
                            if (tvTotalUsers != null) tvTotalUsers.setText(String.valueOf(buyers + admins + sellers));
                        }

                        // Get Pending Count (This requires backend support, adding a safe optInt)
                        if (tvPendingSellers != null) {
                            tvPendingSellers.setText(stats.optString("pending_sellers", "0"));
                        }
                        
                        if (tvTotalSellers != null) {
                            tvTotalSellers.setText(stats.optString("approved_sellers", "0"));
                        }

                        org.json.JSONObject orders = stats.optJSONObject("orders");
                        if (orders != null && tvAcceptedOrders != null) {
                            tvAcceptedOrders.setText(String.valueOf(orders.optInt("Accepted", 0)));
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                });
            }

            @Override
            public void onError(String error) {
                Log.e("ADMIN_STATS", error);
            }
        });
    }
}