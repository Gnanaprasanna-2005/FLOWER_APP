package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ShopListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ShopAdapter adapter;
    private List<JSONObject> shopList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_list);

        ImageView backBtn = findViewById(R.id.back_btn);
        backBtn.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewShops);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new ShopAdapter(shopList, shop -> {
            try {
                Intent intent = new Intent(this, ShopBouquetsActivity.class);
                intent.putExtra("seller_id", shop.getString("user_id"));
                intent.putExtra("shop_name", shop.getString("shop_name"));
                startActivity(intent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        recyclerView.setAdapter(adapter);

        fetchShops();
    }

    private void fetchShops() {
        ApiClient.get("buyer/get_shops.php", new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        shopList.clear();
                        for (int i = 0; i < array.length(); i++) {
                            shopList.add(array.getJSONObject(i));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(ShopListActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }
}
