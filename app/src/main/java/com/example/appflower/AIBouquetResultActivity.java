package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

public class AIBouquetResultActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_bouquet_result);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton sendBtn = findViewById(R.id.send_to_seller_btn);
        TextView editBtn = findViewById(R.id.edit_bouquet_btn);
        ImageView resultImage = findViewById(R.id.generated_bouquet_image);
        TextView resultTitle = findViewById(R.id.ai_result_title);
        TextView resultDesc = findViewById(R.id.ai_result_description);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }
        
        // Get data from Intent
        String imageUrl = getIntent().getStringExtra("image_url");
        String description = getIntent().getStringExtra("description");
        
        Log.d("RESULT_DEBUG", "Received URL: " + imageUrl);
        Log.d("RESULT_DEBUG", "Received Description: " + description);

        if (resultImage != null && imageUrl != null && !imageUrl.isEmpty()) {
            Log.d("RESULT_DEBUG", "Loading image from: " + imageUrl);
            
            // Robust loading with Glide
            Glide.with(this)
                .load(imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.NONE) // Don't cache AI images
                .skipMemoryCache(true) // Always fetch fresh
                .placeholder(R.drawable.flower) // Loading state
                .error(R.drawable.orchidsflower) // Error state - use a real drawable
                .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                    @Override
                    public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                        Log.e("RESULT_DEBUG", "Image load failed", e);
                        runOnUiThread(() -> Toast.makeText(AIBouquetResultActivity.this, "Image failed to load. Long-press to retry.", Toast.LENGTH_LONG).show());
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                        Log.d("RESULT_DEBUG", "Image loaded successfully");
                        return false;
                    }
                })
                .into(resultImage);
                
            // Long press to reload image if it didn't generate correctly
            resultImage.setOnLongClickListener(v -> {
                Toast.makeText(this, "Refreshing image...", Toast.LENGTH_SHORT).show();
                Glide.with(this)
                    .load(imageUrl)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(resultImage);
                return true;
            });
        } else {
            Log.e("RESULT_DEBUG", "Image URL is null or empty!");
            Toast.makeText(this, "No image generated. Please try again.", Toast.LENGTH_LONG).show();
        }
        
        if (resultDesc != null && description != null && !description.isEmpty()) {
            resultDesc.setText(description);
        }

        if (sendBtn != null) {
            sendBtn.setOnClickListener(v -> {
                Intent intent = new Intent(AIBouquetResultActivity.this, SelectFloristActivity.class);
                intent.putExtra("image_url", imageUrl);
                intent.putExtra("description", description);
                intent.putExtra("original_prompt", getIntent().getStringExtra("original_prompt"));
                startActivity(intent);
            });
        }

        if (editBtn != null) {
            editBtn.setOnClickListener(v -> finish());
        }
    }
}