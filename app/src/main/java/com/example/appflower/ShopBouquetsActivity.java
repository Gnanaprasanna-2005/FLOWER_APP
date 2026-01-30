package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ShopBouquetsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BuyerBouquetAdapter adapter;
    private List<JSONObject> bouquetList = new ArrayList<>();
    private String sellerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_bouquets);

        sellerId = getIntent().getStringExtra("seller_id");
        String shopName = getIntent().getStringExtra("shop_name");

        TextView tvTitle = findViewById(R.id.tv_shop_title);
        tvTitle.setText(shopName);

        ImageView backBtn = findViewById(R.id.back_btn);
        backBtn.setOnClickListener(v -> finish());

        ImageView infoBtn = findViewById(R.id.info_btn);
        infoBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, SellerPublicProfileActivity.class);
            intent.putExtra("seller_id", sellerId);
            startActivity(intent);
        });

        recyclerView = findViewById(R.id.recyclerViewBouquets);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        
        adapter = new BuyerBouquetAdapter(bouquetList, bouquet -> {
            // Navigate to Product Details for ordering
            Intent intent = new Intent(this, ProductDetailsActivity.class);
            try {
                intent.putExtra("flower_name", bouquet.getString("name"));
                intent.putExtra("flower_price", "₹" + bouquet.getString("price"));
                intent.putExtra("flower_description", bouquet.getString("description"));
                intent.putExtra("flower_image_url", bouquet.getString("image_url"));
                intent.putExtra("seller_id", sellerId);
                intent.putExtra("bouquet_id", bouquet.getString("id"));
            } catch (Exception e) { e.printStackTrace(); }
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        fetchBouquets();
    }

    private void fetchBouquets() {
        JSONObject postData = new JSONObject();
        try { postData.put("seller_id", sellerId); } catch (Exception e) {}

        ApiClient.post("bouquet/get_bouquets.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        bouquetList.clear();
                        for (int i = 0; i < array.length(); i++) {
                            bouquetList.add(array.getJSONObject(i));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) { e.printStackTrace(); }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(ShopBouquetsActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }
}
