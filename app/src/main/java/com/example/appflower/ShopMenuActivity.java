package com.example.appflower;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ShopMenuActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private String shopId;
    private String shopName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_menu);

        shopId = getIntent().getStringExtra("shop_id");
        shopName = getIntent().getStringExtra("shop_name");

        TextView tvTitle = findViewById(R.id.shop_title);
        if (tvTitle != null) tvTitle.setText(shopName != null ? shopName : "Shop Menu");

        android.widget.ImageView backBtn = findViewById(R.id.back_btn);
        if (backBtn != null) backBtn.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.menu_recycler);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        fetchMenu();
    }

    private void fetchMenu() {
        ApiClient.get("buyer/get_shop_menu.php?shop_id=" + shopId, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONArray data = json.getJSONArray("data");
                        
                        List<ShopMenuAdapter.MenuItem> menuList = new ArrayList<>();
                        for (int i = 0; i < data.length(); i++) {
                            JSONObject item = data.getJSONObject(i);
                            menuList.add(new ShopMenuAdapter.MenuItem(
                                item.getString("id"),
                                item.getString("name"),
                                item.getString("price"),
                                item.optString("image_url", ""),
                                item.optString("description", ""),
                                item.optString("seller_user_id", "1")
                            ));
                        }
                        
                        recyclerView.setAdapter(new ShopMenuAdapter(menuList, ShopMenuActivity.this));
                        
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> android.widget.Toast.makeText(ShopMenuActivity.this, "Error: " + error, android.widget.Toast.LENGTH_SHORT).show());
            }
        });
    }
}
