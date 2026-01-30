package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class SelectFloristActivity extends AppCompatActivity {
    private String selectedSellerId = null;
    private androidx.recyclerview.widget.RecyclerView recyclerView;
    private AppCompatButton sendBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_florist);

        ImageView backBtn = findViewById(R.id.back_btn);
        sendBtn = findViewById(R.id.send_bouquet_btn);
        recyclerView = findViewById(R.id.recycler_florists);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        fetchFlorists();

        if (sendBtn != null) {
            sendBtn.setOnClickListener(v -> {
                if (selectedSellerId == null) {
                    android.widget.Toast.makeText(this, "Please select a florist first", android.widget.Toast.makeText(this, "", 0).LENGTH_SHORT).show();
                    return;
                }
                submitAiRequest();
            });
        }
    }

    private void fetchFlorists() {
        // Mock user location or get from prefs
        org.json.JSONObject postData = new org.json.JSONObject();
        try {
            postData.put("latitude", 13.0827); // Chennai Mock
            postData.put("longitude", 80.2707);
        } catch (Exception e) {
            android.util.Log.e("SELECT_FLORIST", "Error creating post data", e);
        }

        android.util.Log.d("SELECT_FLORIST", "Fetching florists from: " + ApiClient.getBaseUrl() + "buyer/get_nearby_florists.php");

        ApiClient.post("buyer/get_nearby_florists.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                android.util.Log.d("SELECT_FLORIST", "Response received: " + response);
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject jsonObj = new org.json.JSONObject(response);
                        
                        if (!jsonObj.has("data")) {
                            android.util.Log.e("SELECT_FLORIST", "Response missing 'data' field");
                            showMockFlorists();
                            return;
                        }
                        
                        org.json.JSONArray jsonArray = jsonObj.getJSONArray("data");
                        android.util.Log.d("SELECT_FLORIST", "Found " + jsonArray.length() + " florists");
                        
                        if (jsonArray.length() == 0) {
                            android.util.Log.w("SELECT_FLORIST", "No florists found, showing mock data");
                            showMockFlorists();
                            return;
                        }
                        
                        java.util.List<FloristAdapter.Florist> list = new java.util.ArrayList<>();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            org.json.JSONObject obj = jsonArray.getJSONObject(i);
                            list.add(new FloristAdapter.Florist(
                                obj.getString("user_id"),
                                obj.getString("seller_name"),
                                obj.optString("distance", "0.5") + " km",
                                "4.5"
                            ));
                        }
                        recyclerView.setAdapter(new FloristAdapter(list, f -> {
                            selectedSellerId = f.id;
                            if (sendBtn != null) {
                                sendBtn.setText("Send to " + f.name);
                            }
                        }));
                    } catch (Exception e) {
                        android.util.Log.e("SELECT_FLORIST", "Error parsing response", e);
                        android.widget.Toast.makeText(SelectFloristActivity.this, "Error loading florists: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                        showMockFlorists();
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                android.util.Log.e("SELECT_FLORIST", "API Error: " + error);
                runOnUiThread(() -> {
                    android.widget.Toast.makeText(SelectFloristActivity.this, "Network error: " + error, android.widget.Toast.LENGTH_LONG).show();
                    showMockFlorists();
                });
            }
        });
    }
    
    private void showMockFlorists() {
        // use class field
        // Fallback mock data for testing
        java.util.List<FloristAdapter.Florist> mockList = new java.util.ArrayList<>();
        mockList.add(new FloristAdapter.Florist("1", "Rose Garden Florist", "0.5 km", "4.8"));
        mockList.add(new FloristAdapter.Florist("2", "Blooming Petals", "1.2 km", "4.6"));
        mockList.add(new FloristAdapter.Florist("3", "Flower Paradise", "2.0 km", "4.7"));
        recyclerView.setAdapter(new FloristAdapter(mockList, f -> {
            selectedSellerId = f.id;
            if (sendBtn != null) {
                sendBtn.setText("Send to " + f.name);
            }
        }));
        android.widget.Toast.makeText(this, "Showing sample florists (check database)", android.widget.Toast.LENGTH_SHORT).show();
    }

    private void submitAiRequest() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String buyerId = prefs.getString("user_id", "");
        
        org.json.JSONObject postData = new org.json.JSONObject();
        try {
            postData.put("buyer_id", buyerId);
            postData.put("seller_id", selectedSellerId);
            postData.put("image_url", getIntent().getStringExtra("image_url"));
            postData.put("description", getIntent().getStringExtra("description"));
            postData.put("prompt", getIntent().getStringExtra("original_prompt"));
        } catch (Exception e) {}

        ApiClient.post("ai/submit_request.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    android.widget.Toast.makeText(SelectFloristActivity.this, "AI Bouquet Request Sent successfully!", 0).show();
                    startActivity(new Intent(SelectFloristActivity.this, ConfirmationActivity.class));
                    finish();
                });
            }
            @Override
            public void onError(String error) {}
        });
    }
}