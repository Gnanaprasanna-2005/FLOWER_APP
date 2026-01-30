package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProductDetailsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        ImageView backBtn = findViewById(R.id.back_btn);
        ImageView productImage = findViewById(R.id.product_image);
        
        android.widget.TextView tvTitle = findViewById(R.id.product_title);
        android.widget.TextView tvPrice = findViewById(R.id.product_price);
        android.widget.TextView tvRating = findViewById(R.id.product_rating);
        android.widget.TextView tvDesc = findViewById(R.id.product_description);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        // Get Data from Intent
        String name = getIntent().getStringExtra("flower_name");
        String priceString = getIntent().getStringExtra("flower_price");
        String imageUrl = getIntent().getStringExtra("flower_image_url");
        int resId = getIntent().getIntExtra("flower_res_id", 0);
        String desc = getIntent().getStringExtra("flower_description");
        float rating = getIntent().getFloatExtra("flower_rating", 0.0f);
        String sellerId = getIntent().getStringExtra("seller_id");
        String bouquetId = getIntent().getStringExtra("bouquet_id");

        if (name != null) tvTitle.setText(name);
        if (priceString != null) tvPrice.setText(priceString);
        if (desc != null) tvDesc.setText(desc);
        tvRating.setText(rating + " ★");

        if (resId != 0) {
            com.bumptech.glide.Glide.with(this).load(resId).into(productImage);
        } else if (imageUrl != null && !imageUrl.isEmpty()) {
            String fullImgUrl = ApiClient.getBaseUrl() + imageUrl;
            com.bumptech.glide.Glide.with(this).load(fullImgUrl).into(productImage);
        }

        // Quantity and Order Logic
        android.widget.TextView tvQuantity = findViewById(R.id.tv_quantity);
        android.view.View plusBtn = findViewById(R.id.plus_btn);
        android.view.View minusBtn = findViewById(R.id.minus_btn);
        android.widget.Button addToCartBtn = findViewById(R.id.add_to_cart_btn);

        final int[] quantity = {1};

        if (plusBtn != null) {
            plusBtn.setOnClickListener(v -> {
                quantity[0]++;
                tvQuantity.setText(String.valueOf(quantity[0]));
            });
        }

        if (minusBtn != null) {
            minusBtn.setOnClickListener(v -> {
                if (quantity[0] > 1) {
                    quantity[0]--;
                    tvQuantity.setText(String.valueOf(quantity[0]));
                }
            });
        }

        if (addToCartBtn != null) {
            addToCartBtn.setText("BUY NOW"); 
            addToCartBtn.setOnClickListener(v -> {
                // Add to Local Cart with seller info
                CartManager.addItem(name, priceString, resId, imageUrl, quantity[0], sellerId, bouquetId);
                
                android.widget.Toast.makeText(this, name + " added to cart!", android.widget.Toast.LENGTH_SHORT).show();
                
                // Navigate to Cart screen
                startActivity(new android.content.Intent(ProductDetailsActivity.this, CartActivity.class));
                // Optional: finish() if we want to remove this screen from backstack
            });
        }
    }
}