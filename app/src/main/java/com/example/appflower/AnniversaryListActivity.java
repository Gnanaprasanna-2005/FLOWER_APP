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

public class AnniversaryListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_anniversary_list);

        ImageView backBtn = findViewById(R.id.back_btn);
        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch Anniversary Flowers from Backend
        ApiClient.get("bouquet/get_bouquets.php?category=Anniversary", new ApiClient.ApiCallback() {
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
                                4.7f,
                                obj.getString("image_url"),
                                obj.optString("description", ""),
                                obj.getString("seller_user_id")
                            ));
                        }

                        if (flowers.isEmpty()) {
                            flowers.add(new Flower("Angelic Rose Bouquet", "₹1299", 4.2f, R.drawable.red_rose, "Classic anniversary roses."));
                        }

                        FlowersAdapter adapter = new FlowersAdapter(flowers);
                        recyclerView.setAdapter(adapter);

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(AnniversaryListActivity.this, "Error parsing Anniversary blooms", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(AnniversaryListActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }
}