package com.example.appflower;

import android.content.SharedPreferences;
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

public class SellerOrdersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SellerOrderAdapter adapter;
    private List<JSONObject> orderList = new ArrayList<>();
    private String sellerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_orders);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        sellerId = prefs.getString("user_id", "");

        ImageView backBtn = findViewById(R.id.back_btn);
        backBtn.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new SellerOrderAdapter(orderList, (order, action) -> {
            try {
                updateOrder(order.getString("id"), action);
            } catch (Exception e) { e.printStackTrace(); }
        });
        recyclerView.setAdapter(adapter);

        fetchOrders();
    }

    private void fetchOrders() {
        JSONObject postData = new JSONObject();
        try { postData.put("seller_id", sellerId); } catch (Exception e) {}

        ApiClient.post("seller/get_orders.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        orderList.clear();
                        for (int i = 0; i < array.length(); i++) {
                            orderList.add(array.getJSONObject(i));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) { e.printStackTrace(); }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(SellerOrdersActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void updateOrder(String orderId, String status) {
        if ("On the way".equals(status)) {
            showDeliveryDialog(orderId, status);
        } else {
            sendUpdateReq(orderId, status, null, null, null);
        }
    }

    private void showDeliveryDialog(String orderId, String status) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Assign Delivery");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final android.widget.EditText nameInput = new android.widget.EditText(this);
        nameInput.setHint("Delivery Man Name");
        layout.addView(nameInput);

        final android.widget.EditText phoneInput = new android.widget.EditText(this);
        phoneInput.setHint("Driver Phone Number");
        phoneInput.setPadding(0, 20, 0, 20);
        layout.addView(phoneInput);

        final android.widget.EditText timeInput = new android.widget.EditText(this);
        timeInput.setHint("Est. Time (e.g. 30-45 mins)");
        layout.addView(timeInput);

        builder.setView(layout);

        builder.setPositiveButton("Assign", (dialog, which) -> {
            String name = nameInput.getText().toString().trim();
            String phone = phoneInput.getText().toString().trim();
            String time = timeInput.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            } else {
                sendUpdateReq(orderId, status, name, phone, time);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void sendUpdateReq(String orderId, String status, String dmName, String dmPhone, String estTime) {
        JSONObject postData = new JSONObject();
        try {
            postData.put("order_id", orderId);
            postData.put("status", status);
            if (dmName != null) {
                postData.put("delivery_man", dmName);
                postData.put("delivery_phone", dmPhone);
                postData.put("est_time", estTime);
            }
        } catch (Exception e) {}

        ApiClient.post("seller/update_order.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    Toast.makeText(SellerOrdersActivity.this, "Order Status: " + status, Toast.LENGTH_SHORT).show();
                    fetchOrders();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(SellerOrdersActivity.this, "Update Failed", Toast.LENGTH_SHORT).show());
            }
        });
    }
}