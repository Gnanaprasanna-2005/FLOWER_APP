package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

public class ManageSellersActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private SellerApprovalAdapter adapter;
    private java.util.List<org.json.JSONObject> sellerList = new java.util.ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_sellers);

        recyclerView = findViewById(R.id.recyclerViewSellers);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        
        adapter = new SellerApprovalAdapter(sellerList, seller -> {
            try {
                String shopName = seller.getString("shop_name");
                new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Approve Seller")
                    .setMessage("Are you sure you want to approve '" + shopName + "'? They will be notified via email and can start selling immediately.")
                    .setPositiveButton("Approve", (dialog, which) -> {
                        try {
                            approveSeller(seller.getString("id"));
                        } catch (org.json.JSONException e) {
                            e.printStackTrace();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            } catch (org.json.JSONException e) {
                e.printStackTrace();
            }
        });
        recyclerView.setAdapter(adapter);

        fetchSellers();

        View navDash = findViewById(R.id.nav_dash);
        View navOrders = findViewById(R.id.nav_orders);
        View navSettings = findViewById(R.id.nav_settings);

        // Footer Navigation
        if (navDash != null) {
            navDash.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminDashboardActivity.class));
                finish();
            });
        }

        if (navOrders != null) {
            navOrders.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminOrdersActivity.class));
                finish();
            });
        }

        if (navSettings != null) {
            navSettings.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminProfileActivity.class));
                finish();
            });
        }
    }

    private void fetchSellers() {
        ApiClient.get("admin/get_all_sellers.php", new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONArray array = new org.json.JSONArray(response);
                        sellerList.clear();
                        for (int i = 0; i < array.length(); i++) {
                            sellerList.add(array.getJSONObject(i));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (org.json.JSONException e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> android.widget.Toast.makeText(ManageSellersActivity.this, "Error fetching sellers", android.widget.Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void approveSeller(String sellerId) {
        org.json.JSONObject data = new org.json.JSONObject();
        try {
            data.put("seller_id", sellerId);
        } catch (org.json.JSONException e) {
            e.printStackTrace();
        }

        ApiClient.post("admin/approve_seller.php", data, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject res = new org.json.JSONObject(response);
                        if (res.getString("status").equals("success")) {
                            android.widget.Toast.makeText(ManageSellersActivity.this, "Seller Approved!", android.widget.Toast.LENGTH_SHORT).show();
                            fetchSellers(); // Refresh list
                        } else {
                            android.widget.Toast.makeText(ManageSellersActivity.this, res.getString("message"), android.widget.Toast.LENGTH_SHORT).show();
                        }
                    } catch (org.json.JSONException e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> android.widget.Toast.makeText(ManageSellersActivity.this, "Error approving seller", android.widget.Toast.LENGTH_SHORT).show());
            }
        });
    }
}