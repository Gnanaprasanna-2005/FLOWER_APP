package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import java.util.List;

public class PaymentDetailsActivity extends AppCompatActivity {
    private String selectedPaymentMethod = "NONE";
    private AppCompatButton phonePeBtn;
    private AppCompatButton codBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_details);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton orderPlacedBtn = findViewById(R.id.order_placed_btn);
        phonePeBtn = findViewById(R.id.phonepe_btn);
        codBtn = findViewById(R.id.cod_btn);

        if (orderPlacedBtn != null) {
            orderPlacedBtn.setEnabled(false);
            orderPlacedBtn.setAlpha(0.5f);
            orderPlacedBtn.setOnClickListener(v -> {
                placeOrderInBackend(selectedPaymentMethod);
            });
        }

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (phonePeBtn != null) {
            phonePeBtn.setOnClickListener(v -> {
                selectedPaymentMethod = "PhonePe";
                if (orderPlacedBtn != null) {
                    orderPlacedBtn.setEnabled(true);
                    orderPlacedBtn.setAlpha(1.0f);
                }
                
                // Update selection indicators (keep original colors)
                updatePaymentSelection("phonepe");
                
                Toast.makeText(this, "✅ PhonePe selected", Toast.LENGTH_SHORT).show();
            });
        }

        if (codBtn != null) {
            codBtn.setOnClickListener(v -> {
                selectedPaymentMethod = "COD";
                if (orderPlacedBtn != null) {
                    orderPlacedBtn.setEnabled(true);
                    orderPlacedBtn.setAlpha(1.0f);
                }

                // Update selection indicators (keep original colors)
                updatePaymentSelection("cod");

                Toast.makeText(this, "✅ Cash on Delivery selected", Toast.LENGTH_SHORT).show();
            });
        }
    }

    /**
     * Update payment selection indicators without changing button colors
     */
    private void updatePaymentSelection(String selected) {
        // Reset both buttons to default state (no tint, normal alpha)
        if (phonePeBtn != null) {
            phonePeBtn.setBackgroundTintList(null);
            phonePeBtn.setAlpha(0.7f);
        }
        if (codBtn != null) {
            codBtn.setBackgroundTintList(null);
            codBtn.setAlpha(0.7f);
        }

        // Highlight selected button (increase alpha, keep original color)
        if (selected.equals("phonepe") && phonePeBtn != null) {
            phonePeBtn.setAlpha(1.0f);
            // Add a subtle border effect by keeping original background
        } else if (selected.equals("cod") && codBtn != null) {
            codBtn.setAlpha(1.0f);
        }
    }

    private void placeOrderInBackend(String method) {
        android.content.SharedPreferences sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        android.content.SharedPreferences appPrefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        
        String buyerId = sessionPrefs.getString("user_id", "");
        String address = appPrefs.getString("selected_delivery_address", "No Address Provided");
        
        if (buyerId.isEmpty()) {
            Toast.makeText(this, "Please Login to continue", Toast.LENGTH_SHORT).show();
            return;
        }

        org.json.JSONObject postData = new org.json.JSONObject();
        try {
            postData.put("buyer_id", buyerId);
            postData.put("delivery_address", address);
            postData.put("payment_method", method);
            
            String customRequestId = getIntent().getStringExtra("custom_bouquet_id");
            String customPrice = getIntent().getStringExtra("total_price");
            String sellerId = getIntent().getStringExtra("seller_id");

            org.json.JSONArray itemsArray = new org.json.JSONArray();
            
            if (customRequestId != null) {
                // This is a custom AI request purchase
                org.json.JSONObject obj = new org.json.JSONObject();
                obj.put("ai_request_id", Integer.parseInt(customRequestId));
                obj.put("quantity", 1);
                obj.put("price", Double.parseDouble(customPrice));
                itemsArray.put(obj);
                postData.put("seller_id", Integer.parseInt(sellerId));
            } else {
                // Regular cart purchase
                List<CartManager.CartItem> items = CartManager.getCartItems();
                if (!items.isEmpty()) {
                    // Set global seller_id from the first item (Simplified for single-seller checkout)
                    postData.put("seller_id", Integer.parseInt(items.get(0).getSellerId()));
                }
                
                for (CartManager.CartItem item : items) {
                    org.json.JSONObject obj = new org.json.JSONObject();
                    obj.put("bouquet_id", Integer.parseInt(item.getBouquetId()));
                    obj.put("quantity", item.getQuantity());
                    String cleanPrice = item.getPrice().replaceAll("[^\\d.]", "");
                    obj.put("price", Double.parseDouble(cleanPrice));
                    itemsArray.put(obj);
                }
            }
            postData.put("items", itemsArray);
        } catch (Exception e) {}

        ApiClient.post("buyer/place_order.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    Toast.makeText(PaymentDetailsActivity.this, "Order successfully placed!", Toast.LENGTH_LONG).show();
                    CartManager.clearCart();
                    Intent intent = new Intent(PaymentDetailsActivity.this, TrackOrderActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(PaymentDetailsActivity.this, "Failed to place order: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }
}