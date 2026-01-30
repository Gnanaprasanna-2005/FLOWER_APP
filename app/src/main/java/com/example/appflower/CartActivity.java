package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class CartActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        ImageView backBtn = findViewById(R.id.back_btn);
        Button checkoutBtn = findViewById(R.id.checkout_btn);
        androidx.recyclerview.widget.RecyclerView recyclerView = findViewById(R.id.recyclerView);
        
        android.widget.TextView tvSubtotal = findViewById(R.id.tv_subtotal);
        android.widget.TextView tvDelivery = findViewById(R.id.tv_delivery_fee);
        android.widget.TextView tvTotal = findViewById(R.id.tv_total);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        // Setup RecyclerView
        CartAdapter adapter = new CartAdapter(CartManager.getCartItems(), this::updateTotals);
        recyclerView.setAdapter(adapter);

        updateTotals();

        if (checkoutBtn != null) {
            checkoutBtn.setOnClickListener(v -> {
                if (CartManager.getCartItems().isEmpty()) {
                    android.widget.Toast.makeText(this, "Your cart is empty!", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    startActivity(new Intent(CartActivity.this, DeliveryDetailsActivity.class));
                }
            });
        }
    }

    private void updateTotals() {
        android.widget.TextView tvSubtotal = findViewById(R.id.tv_subtotal);
        android.widget.TextView tvTotal = findViewById(R.id.tv_total);
        
        double subtotal = CartManager.getTotalPrice();
        double delivery = 50.0;
        double total = subtotal + delivery;

        tvSubtotal.setText("₹" + (int)subtotal);
        tvTotal.setText("₹" + (int)total);
    }
}