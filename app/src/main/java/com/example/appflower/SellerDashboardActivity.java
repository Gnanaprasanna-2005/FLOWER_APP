package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class SellerDashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_dashboard);

        // Find navigation views
        View navAdd = findViewById(R.id.nav_add);
        View navOrders = findViewById(R.id.nav_orders);
        View navProfile = findViewById(R.id.nav_profile);

        // Quick Action cards
        View cardTotalOrders = findViewById(R.id.card_total_orders);
        View cardRevenue = findViewById(R.id.card_revenue);
        View actionAddBouquet = findViewById(R.id.action_add_bouquet);
        View actionViewOrders = findViewById(R.id.action_view_orders);
        View actionAiRequests = findViewById(R.id.action_ai_requests);
        View viewAllBouquets = findViewById(R.id.view_all_bouquets);


        // --- NAVIGATION LOGIC ---
        if (actionAiRequests != null) {
            actionAiRequests.setOnClickListener(v -> startActivity(new Intent(this, SellerAIRequestsActivity.class)));
        }

        // Navigate to Profile
        if (navProfile != null) {
            navProfile.setOnClickListener(v -> startActivity(new Intent(this, SellerProfileActivity.class)));
        }

        // Navigate to Add Bouquet
        if (navAdd != null) {
            navAdd.setOnClickListener(v -> startActivity(new Intent(this, AddBouquetActivity.class)));
        }
        if (actionAddBouquet != null) {
            actionAddBouquet.setOnClickListener(v -> startActivity(new Intent(this, AddBouquetActivity.class)));
        }


        // Navigate to Orders
        if (navOrders != null) {
            navOrders.setOnClickListener(v -> startActivity(new Intent(this, SellerOrdersActivity.class)));
        }
        if (cardTotalOrders != null) {
            cardTotalOrders.setOnClickListener(v -> startActivity(new Intent(this, SellerOrdersActivity.class)));
        }
        if (actionViewOrders != null) {
            actionViewOrders.setOnClickListener(v -> startActivity(new Intent(this, SellerOrdersActivity.class)));
        }

        // Navigate to Revenue
        if (cardRevenue != null) {
            cardRevenue.setOnClickListener(v -> startActivity(new Intent(this, RevenueActivity.class)));
        }

        // Navigate to All Bouquets
        if (viewAllBouquets != null) {
            viewAllBouquets.setOnClickListener(v -> startActivity(new Intent(this, SellerBouquetsActivity.class)));
        }

        recyclerView = findViewById(R.id.recycler_bouquets);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 1)); // 1 for Dashboard card style or 2 for grid
            // Switching to grid for better dashboard look
            ((androidx.recyclerview.widget.GridLayoutManager)recyclerView.getLayoutManager()).setSpanCount(2);
        }
    }

    private androidx.recyclerview.widget.RecyclerView recyclerView;

    @Override
    protected void onResume() {
        super.onResume();
        checkNotifications();
        fetchBouquets();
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
                            String shopName = data.getString("shop_name");
                            String phone = data.optString("phone", "");
                            String email = data.optString("contact_email", "");

                            // Sync with UserSession for Settings screen
                            android.content.SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("username", shopName);
                            editor.putString("phone", phone);
                            editor.putString("email", email);
                            editor.apply();

                            android.widget.TextView dashboardTitle = findViewById(R.id.dashboardTitle);
                            if (dashboardTitle != null) {
                                dashboardTitle.setText(shopName);
                            }

                            android.widget.TextView tvOrders = findViewById(R.id.tv_total_orders);
                            android.widget.TextView tvBouquets = findViewById(R.id.tv_total_bouquets);
                            if (tvOrders != null) tvOrders.setText(data.optString("order_count", "0"));
                            if (tvBouquets != null) tvBouquets.setText(data.optString("bouquet_count", "0"));
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                });
            }
            @Override
            public void onError(String error) {}
        });
    }

    private void fetchBouquets() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        
        if (userId.isEmpty() || recyclerView == null) return;

        org.json.JSONObject postData = new org.json.JSONObject();
        try {
            postData.put("seller_id", userId);
        } catch (org.json.JSONException e) {}

        ApiClient.post("bouquet/get_bouquets.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONArray jsonArray = new org.json.JSONArray(response);
                        java.util.List<BouquetManager.SellerBouquet> bouquetList = new java.util.ArrayList<>();
                        
                        // Limit to top 4 for dashboard
                        int limit = Math.min(jsonArray.length(), 4);
                        for (int i = 0; i < limit; i++) {
                            org.json.JSONObject obj = jsonArray.getJSONObject(i);
                            String imgUrl = obj.optString("image_url");
                            if (!imgUrl.isEmpty() && !imgUrl.startsWith("http")) {
                                imgUrl = ApiClient.getBaseUrl() + imgUrl;
                            }
                            bouquetList.add(new BouquetManager.SellerBouquet(
                                obj.optString("name"),
                                "₹" + obj.optString("price"),
                                obj.optString("description"),
                                obj.optString("category", "General"),
                                imgUrl
                            ));
                        }
                        
                        SellerBouquetAdapter adapter = new SellerBouquetAdapter(bouquetList, bouquet -> {
                            Intent intent = new Intent(SellerDashboardActivity.this, ProductDetailsActivity.class);
                            intent.putExtra("flower_name", bouquet.getName());
                            intent.putExtra("flower_price", bouquet.getPrice());
                            intent.putExtra("flower_image_url", bouquet.getImageUri());
                            intent.putExtra("flower_description", bouquet.getDescription());
                            intent.putExtra("flower_rating", 4.9f);
                            startActivity(intent);
                        });
                        recyclerView.setAdapter(adapter);
                    } catch (Exception e) { e.printStackTrace(); }
                });
            }

            @Override
            public void onError(String error) {}
        });
    }

    private void checkNotifications() {
        if (NotificationManager.hasNotifications()) {
            NotificationManager.SellerNotification note = NotificationManager.pollNotification();
            
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(note.getTitle())
                .setMessage(note.getMessage())
                .setPositiveButton("View Orders", (dialog, which) -> {
                    startActivity(new Intent(this, SellerOrdersActivity.class));
                })
                .setNegativeButton("Later", null)
                .show();
        }
        
        // Also check for AI requests
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String sellerId = prefs.getString("user_id", "");
        if (sellerId.isEmpty()) return;

        org.json.JSONObject postData = new org.json.JSONObject();
        try { postData.put("seller_id", sellerId); } catch (Exception e) {}

        ApiClient.post("seller/get_ai_requests.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject json = new org.json.JSONObject(response);
                        if (!"success".equals(json.getString("status"))) return;
                        org.json.JSONArray array = json.getJSONArray("data");
                        if (array.length() > 0) {
                            new androidx.appcompat.app.AlertDialog.Builder(SellerDashboardActivity.this)
                                .setTitle("✨ New AI Bouquet Request!")
                                .setMessage("A buyer has sent a custom bouquet design for a quote. Please check and provide your price.")
                                .setPositiveButton("Check Requests", (dialog, which) -> {
                                    startActivity(new Intent(SellerDashboardActivity.this, SellerAIRequestsActivity.class));
                                })
                                .setNegativeButton("Ignore", null)
                                .show();
                        }
                    } catch (Exception e) {}
                });
            }
            @Override
            public void onError(String error) {}
        });
    }
}