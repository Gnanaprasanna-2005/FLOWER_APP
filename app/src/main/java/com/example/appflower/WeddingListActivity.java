package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;

public class WeddingListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wedding_list);

        ImageView backBtn = findViewById(R.id.back_btn);
        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch Wedding Flowers from Backend
        ApiClient.get("bouquet/get_bouquets.php?category=Wedding", new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        ArrayList<Flower> flowers = new ArrayList<>();
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            flowers.add(new Flower(
                                obj.getString("id"),
                                obj.getString("name"),
                                "₹" + obj.getString("price"),
                                5.0f,
                                obj.getString("image_url"),
                                obj.optString("description", ""),
                                obj.getString("seller_user_id")
                            ));
                        }
                        
                        if (flowers.isEmpty()) {
                            // Add some fallback mock data if backend specifically returns empty
                            flowers.add(new Flower("Bridal White Bouquet", "₹5000", 5.0f, R.drawable.wedd1, "Exquisite bridal bouquet."));
                        }

                        FlowersAdapter adapter = new FlowersAdapter(flowers);
                        recyclerView.setAdapter(adapter);

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(WeddingListActivity.this, "Error parsing Wedding blooms", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(WeddingListActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }
}