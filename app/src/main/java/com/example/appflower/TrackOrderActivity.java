package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class TrackOrderActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_order);

        ImageView backBtn = findViewById(R.id.back_btn);
        android.widget.TextView tvTrackAddress = findViewById(R.id.tv_track_address);
        android.widget.LinearLayout itemsContainer = findViewById(R.id.track_items_container);
        
        android.content.SharedPreferences sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        android.content.SharedPreferences appPrefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String buyerId = sessionPrefs.getString("user_id", "");

        if (buyerId.isEmpty()) {
            android.widget.Toast.makeText(this, "Please Login to Track Orders", android.widget.Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display the selected delivery address from Delivery Details
        String selectedAddress = appPrefs.getString("selected_delivery_address", "");
        if (tvTrackAddress != null && !selectedAddress.isEmpty()) {
            tvTrackAddress.setText(selectedAddress);
        }

        android.widget.TextView tvRecipient = findViewById(R.id.tv_recipient_name);
        if (tvRecipient != null) {
            String recipient = appPrefs.getString("selected_recipient_name", sessionPrefs.getString("username", "Buyer"));
            tvRecipient.setText(recipient);
        }

        fetchOrders(buyerId, itemsContainer);
        
        if (backBtn != null) {
            backBtn.setOnClickListener(v -> {
                Intent intent = new Intent(TrackOrderActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }
    }

    private void fetchOrders(String buyerId, android.widget.LinearLayout itemsContainer) {
        ApiClient.get("buyer/get_orders.php?buyer_id=" + buyerId, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONArray array = new org.json.JSONArray(response);
                        if (array.length() == 0) return;
                        
                        itemsContainer.removeAllViews();
                        
                        // Use the latest order for the main tracking timeline
                        org.json.JSONObject latestOrder = array.getJSONObject(0);
                        String status = latestOrder.getString("status");
                        
                        // Only use backend address if no local address is saved
                        android.content.SharedPreferences appPrefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                        String localAddress = appPrefs.getString("selected_delivery_address", "");
                        
                        if (localAddress.isEmpty()) {
                            String address = latestOrder.optString("delivery_address", "No address found");
                            android.widget.TextView tvTrackAddress = findViewById(R.id.tv_track_address);
                            if (tvTrackAddress != null) tvTrackAddress.setText(address);
                        }
                        
                        updateTimeline(status);

                        for (int i = 0; i < array.length(); i++) {
                            org.json.JSONObject order = array.getJSONObject(i);
                            android.view.View itemView = getLayoutInflater().inflate(R.layout.item_track_order_product, itemsContainer, false);
                            
                            android.widget.TextView tvName = itemView.findViewById(R.id.tv_product_name);
                            android.widget.TextView tvSeller = itemView.findViewById(R.id.tv_seller_name);
                            android.widget.TextView tvOrder = itemView.findViewById(R.id.tv_order_number);
                            android.widget.TextView tvPriceQty = itemView.findViewById(R.id.tv_price_qty);
                            android.widget.TextView tvStatus = itemView.findViewById(R.id.tv_delivery_status);

                            tvName.setText(order.getString("bouquet_name"));
                            tvSeller.setText(order.getString("shop_name"));
                            tvOrder.setText("Order #ORD-" + order.getString("id"));
                            tvPriceQty.setText("Total: ₹" + order.getString("total_price"));
                            if (tvStatus != null) tvStatus.setText(order.getString("status"));

                            itemsContainer.addView(itemView);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> android.widget.Toast.makeText(TrackOrderActivity.this, "Error: " + error, android.widget.Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void updateTimeline(String status) {
        android.widget.ImageView dot1 = findViewById(R.id.dot1); // Confirmed
        android.widget.ImageView dot2 = findViewById(R.id.dot2); // Preparing
        android.widget.ImageView dot3 = findViewById(R.id.dot3); // Out for Delivery
        android.widget.ImageView dot4 = findViewById(R.id.dot4); // Delivered
        
        android.view.View line1 = findViewById(R.id.line1);
        android.view.View line2 = findViewById(R.id.line2);
        android.view.View line3 = findViewById(R.id.line3);

        int pink = android.graphics.Color.parseColor("#F06292");
        int gray = android.graphics.Color.parseColor("#EEEEEE");
        int tickIcon = android.R.drawable.checkbox_on_background;

        // Reset all to gray (except first which is always confirmed for tracking)
        dot2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F5F5F5")));
        dot3.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F5F5F5")));
        dot4.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F5F5F5")));
        line1.setBackgroundColor(gray);
        line2.setBackgroundColor(gray);
        line3.setBackgroundColor(gray);

        // Confirmed Step (Always Done)
        dot1.setImageResource(tickIcon);
        dot1.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));

        if (status.equalsIgnoreCase("Preparing")) {
            line1.setBackgroundColor(pink);
            dot2.setImageResource(tickIcon);
            dot2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));
        } else if (status.equalsIgnoreCase("Out for Delivery")) {
            line1.setBackgroundColor(pink);
            dot2.setImageResource(tickIcon);
            dot2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));
            line2.setBackgroundColor(pink);
            dot3.setImageResource(tickIcon);
            dot3.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));
        } else if (status.equalsIgnoreCase("Delivered")) {
            line1.setBackgroundColor(pink);
            dot2.setImageResource(tickIcon);
            dot2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));
            line2.setBackgroundColor(pink);
            dot3.setImageResource(tickIcon);
            dot3.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));
            line3.setBackgroundColor(pink);
            dot4.setImageResource(tickIcon);
            dot4.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));
        }
    }
}