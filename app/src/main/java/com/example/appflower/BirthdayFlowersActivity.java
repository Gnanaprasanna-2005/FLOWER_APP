package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.Toast;
import java.util.List;


public class BirthdayFlowersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_birthday_flowers);

        ImageView backBtn = findViewById(R.id.back_btn);
        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch data from backend
        ApiClient.get("bouquet/get_bouquets.php?category=Birthday", new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        java.util.ArrayList<Flower> flowers = new java.util.ArrayList<>();
                        org.json.JSONArray array = new org.json.JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            org.json.JSONObject obj = array.getJSONObject(i);
                            
                            flowers.add(new Flower(
                                obj.getString("id"),
                                obj.getString("name"),
                                "₹" + obj.getString("price"),
                                4.5f,
                                obj.getString("image_url"),
                                obj.optString("description", ""),
                                obj.getString("seller_user_id")
                            ));
                        }
                        
                        FlowersAdapter adapter = new FlowersAdapter(flowers);
                        recyclerView.setAdapter(adapter);
                        
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(BirthdayFlowersActivity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(BirthdayFlowersActivity.this, "Error fetching data: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }
}