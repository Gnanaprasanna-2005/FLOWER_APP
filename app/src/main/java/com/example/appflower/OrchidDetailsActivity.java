package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OrchidDetailsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orchid_details);

        ImageView backBtn = findViewById(R.id.back_btn);
        TextView strikePrice = findViewById(R.id.orchid_strike_price);
        
        // Quantity and Cart Logic
        android.widget.TextView tvQuantity = findViewById(R.id.tv_quantity);
        ImageView plusBtn = findViewById(R.id.plus_btn);
        ImageView minusBtn = findViewById(R.id.minus_btn);
        android.widget.Button addToCartBtn = findViewById(R.id.add_to_cart_btn);

        final int[] quantity = {1};

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (strikePrice != null) {
            strikePrice.setPaintFlags(strikePrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        }
        
        if (plusBtn != null && tvQuantity != null) {
            plusBtn.setOnClickListener(v -> {
                quantity[0]++;
                tvQuantity.setText(String.valueOf(quantity[0]));
            });
        }

        if (minusBtn != null && tvQuantity != null) {
            minusBtn.setOnClickListener(v -> {
                if (quantity[0] > 1) {
                    quantity[0]--;
                    tvQuantity.setText(String.valueOf(quantity[0]));
                }
            });
        }

        if (addToCartBtn != null) {
            addToCartBtn.setOnClickListener(v -> {
                String name = "Orchid Elegance";
                String price = "₹1299";
                int resId = R.drawable.orchidsflower; // Fixed drawable name
                CartManager.addItem(name, price, resId, "", quantity[0], "1", "0");
                android.widget.Toast.makeText(this, "Added to Cart!", android.widget.Toast.LENGTH_SHORT).show();
                startActivity(new android.content.Intent(this, CartActivity.class));
            });
        }
    }
}