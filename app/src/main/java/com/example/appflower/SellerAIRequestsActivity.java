package com.example.appflower;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class SellerAIRequestsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TextView emptyView;
    private List<JSONObject> requestList = new ArrayList<>();
    private SellerAIRequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_ai_requests);

        ImageView backBtn = findViewById(R.id.back_btn);
        recyclerView = findViewById(R.id.recycler_ai_requests);
        emptyView = findViewById(R.id.empty_view);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SellerAIRequestAdapter(requestList, request -> {
            // Show price entry dialog
            try {
                String requestId = request.getString("id");
                String buyerName = request.getString("buyer_name");
                String img = request.getString("image_url");
                String desc = request.getString("description");

                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
                builder.setTitle("Quote for " + buyerName);
                
                android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
                layout.setOrientation(android.widget.LinearLayout.VERTICAL);
                layout.setPadding(40, 20, 40, 20);

                ImageView iv = new ImageView(this);
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(500, 500);
                lp.gravity = android.view.Gravity.CENTER;
                iv.setLayoutParams(lp);
                com.bumptech.glide.Glide.with(this).load(img).into(iv);
                layout.addView(iv);

                TextView tv = new TextView(this);
                tv.setText("\nDescription: " + desc + "\n");
                layout.addView(tv);

                android.widget.EditText priceEt = new android.widget.EditText(this);
                priceEt.setHint("Enter Price (₹)");
                priceEt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
                layout.addView(priceEt);

                builder.setView(layout);

                builder.setPositiveButton("Send Quote", (dialog, which) -> {
                    String price = priceEt.getText().toString().trim();
                    if (price.isEmpty()) {
                        Toast.makeText(this, "Please enter a price", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    submitQuote(requestId, price);
                });
                builder.setNegativeButton("Ignore", null);
                builder.show();
            } catch (Exception e) {}
        });
        recyclerView.setAdapter(adapter);

        fetchAIRequests();
    }

    private void submitQuote(String requestId, String price) {
        JSONObject postData = new JSONObject();
        try {
            postData.put("request_id", requestId);
            postData.put("price", price);
        } catch (Exception e) {}

        ApiClient.post("seller/quote_ai_request.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    Toast.makeText(SellerAIRequestsActivity.this, "Price quotation sent!", Toast.LENGTH_SHORT).show();
                    fetchAIRequests();
                });
            }
            @Override
            public void onError(String error) {}
        });
    }

    private void fetchAIRequests() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String sellerId = prefs.getString("user_id", "");

        JSONObject postData = new JSONObject();
        try {
            postData.put("seller_id", sellerId);
        } catch (Exception e) {}

        ApiClient.post("seller/get_ai_requests.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (!"success".equals(json.getString("status"))) return;
                        
                        JSONArray array = json.getJSONArray("data");
                        requestList.clear();
                        for (int i = 0; i < array.length(); i++) {
                            requestList.add(array.getJSONObject(i));
                        }
                        
                        if (requestList.isEmpty()) {
                            emptyView.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            emptyView.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                            adapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(SellerAIRequestsActivity.this, "Error fetching requests", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
