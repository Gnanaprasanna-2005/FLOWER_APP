package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

public class SellerBouquetsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_bouquets);

        ImageView backBtn = findViewById(R.id.back_btn);
        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        
        // Fetch bouquets from backend
        // Get Seller ID
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        
        if (!userId.isEmpty() && recyclerView != null) {
            org.json.JSONObject postData = new org.json.JSONObject();
            try {
                postData.put("seller_id", userId);
            } catch (org.json.JSONException e) {
                e.printStackTrace();
            }
            
            ApiClient.post("bouquet/get_bouquets.php", postData, new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    runOnUiThread(() -> {
                        try {
                            org.json.JSONArray jsonArray = new org.json.JSONArray(response);
                            java.util.List<BouquetManager.SellerBouquet> bouquetList = new java.util.ArrayList<>();
                            
                            for (int i = 0; i < jsonArray.length(); i++) {
                                org.json.JSONObject obj = jsonArray.getJSONObject(i);
                                String name = obj.optString("name");
                                String price = "₹" + obj.optString("price");
                                String desc = obj.optString("description");
                                String cat = obj.optString("category", "General");
                                String imgUrl = obj.optString("image_url");
                                
                                // Construct full URL properly
                                if (!imgUrl.isEmpty() && !imgUrl.startsWith("http")) {
                                    // Remove 'flower_app_backend/' if double included
                                    // Our BASE_URL is .../flower_app_backend/
                                    // imgUrl is uploads/xxx
                                    // So simply concat
                                    String baseUrl = ApiClient.getBaseUrl();
                                    if (baseUrl.endsWith("/") && imgUrl.startsWith("/")) {
                                        imgUrl = baseUrl + imgUrl.substring(1);
                                    } else {
                                        imgUrl = baseUrl + imgUrl;
                                    }
                                }
                                
                                BouquetManager.SellerBouquet item = new BouquetManager.SellerBouquet(name, price, desc, cat, imgUrl);
                                bouquetList.add(item);
                            }
                            
                                SellerBouquetAdapter adapter = new SellerBouquetAdapter(bouquetList, bouquet -> {
                                    android.content.Intent intent = new android.content.Intent(SellerBouquetsActivity.this, ProductDetailsActivity.class);
                                    intent.putExtra("flower_name", bouquet.getName());
                                    intent.putExtra("flower_price", bouquet.getPrice());
                                    intent.putExtra("flower_image_url", bouquet.getImageUri());
                                    intent.putExtra("flower_description", bouquet.getDescription());
                                    intent.putExtra("flower_rating", 4.8f);
                                    startActivity(intent);
                                });
                                recyclerView.setAdapter(adapter);
                            
                        } catch (org.json.JSONException e) {
                            e.printStackTrace();
                            android.widget.Toast.makeText(SellerBouquetsActivity.this, "Error parsing bouquets", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onError(String error) {
                     runOnUiThread(() -> {
                         android.widget.Toast.makeText(SellerBouquetsActivity.this, "Failed to load bouquets: " + error, android.widget.Toast.LENGTH_SHORT).show();
                     });
                }
            });
        }


        // Footer Navigation
        View navHome = findViewById(R.id.nav_home);
        View navAdd = findViewById(R.id.nav_add);
        View navOrders = findViewById(R.id.nav_orders);
        View navProfile = findViewById(R.id.nav_profile);

        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                startActivity(new android.content.Intent(this, SellerDashboardActivity.class));
                finish();
            });
        }

        if (navAdd != null) {
            navAdd.setOnClickListener(v -> {
                startActivity(new android.content.Intent(this, AddBouquetActivity.class));
                finish();
            });
        }

        if (navOrders != null) {
            navOrders.setOnClickListener(v -> {
                startActivity(new android.content.Intent(this, SellerOrdersActivity.class));
                finish();
            });
        }

        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                startActivity(new android.content.Intent(this, SellerProfileActivity.class));
                finish();
            });
        }
    }
}