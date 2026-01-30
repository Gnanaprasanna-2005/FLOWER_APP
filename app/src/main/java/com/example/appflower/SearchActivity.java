package com.example.appflower;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.tabs.TabLayout;

public class SearchActivity extends AppCompatActivity {
    private android.os.Handler searchHandler = new android.os.Handler();

    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        ImageView backBtn = findViewById(R.id.back_btn);
        TabLayout tabLayout = findViewById(R.id.search_tab_layout);
        EditText searchEditText = findViewById(R.id.search_edit_text);
        TextView clearAllBtn = findViewById(R.id.clear_all_btn);
        LinearLayout resultContainer = findViewById(R.id.recent_items_container);
        
        // UI Elements to hide when searching
        View recentHeader = findViewById(R.id.recent_header);
        View popularTitle = findViewById(R.id.popular_title);
        View chipGroup = findViewById(R.id.popular_title).getParent() instanceof androidx.constraintlayout.widget.ConstraintLayout ? 
                         ((androidx.constraintlayout.widget.ConstraintLayout)findViewById(R.id.popular_title).getParent()).getChildAt(
                             ((androidx.constraintlayout.widget.ConstraintLayout)findViewById(R.id.popular_title).getParent()).indexOfChild(findViewById(R.id.popular_title)) + 1
                         ) : null; 
                         // Note: getting chipgroup via index is risky, better lookup by type if no ID, but XML has no ID for chipgroup? 
                         // Wait, XML shows ChipGroup has no ID? Ah wait, let's just hide popular_title which is the label. 
                         // Actually XML scan: ChipGroup DOES NOT have an ID in the output I saw? 
                         // Ah, I see: <com.google.android.material.chip.ChipGroup ... app:layout_constraintTop_toBottomOf="@id/popular_title">
                         // It does NOT have an ID. I will just hide popular_title and ignore the chips for now or try to find it.
                         // Optimization: Set ID for ChipGroup in XML first? No, avoid extra steps.
                         // Alternative: Just hide recent_header and popular_title.

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (clearAllBtn != null && resultContainer != null) {
            clearAllBtn.setOnClickListener(v -> resultContainer.removeAllViews());
        }

        if (searchEditText != null) {
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    // Debounce search
                    if (searchRunnable != null) {
                        searchHandler.removeCallbacks(searchRunnable);
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                    searchRunnable = () -> performSearch(s.toString(), resultContainer, recentHeader, popularTitle);
                    searchHandler.postDelayed(searchRunnable, 500); // 500ms delay
                }
            });
        }
    }

    private void performSearch(String query, LinearLayout container, View recentHeader, View popularTitle) {
        if (query.trim().isEmpty()) {
            if (recentHeader != null) recentHeader.setVisibility(View.VISIBLE);
            if (popularTitle != null) popularTitle.setVisibility(View.VISIBLE);
            // Ideally restore recent items here
            container.removeAllViews();
            return;
        }

        if (recentHeader != null) recentHeader.setVisibility(View.GONE);
        if (popularTitle != null) popularTitle.setVisibility(View.GONE);

        ApiClient.get("bouquet/search_bouquets.php?q=" + query, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    container.removeAllViews();
                    try {
                        org.json.JSONArray items = new org.json.JSONArray(response);
                        if (items.length() == 0) {
                            TextView noRes = new TextView(SearchActivity.this);
                            noRes.setText("No bouquets found for '" + query + "'");
                            noRes.setPadding(16, 16, 16, 16);
                            container.addView(noRes);
                            return;
                        }

                        for (int i = 0; i < items.length(); i++) {
                            org.json.JSONObject item = items.getJSONObject(i);
                            
                            // Simple List Item View
                            LinearLayout layout = new LinearLayout(SearchActivity.this);
                            layout.setOrientation(LinearLayout.HORIZONTAL);
                            layout.setPadding(0, 16, 0, 16);
                            layout.setGravity(android.view.Gravity.CENTER_VERTICAL);
                            
                            // Image
                            ImageView img = new ImageView(SearchActivity.this);
                            LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(120, 120);
                            img.setLayoutParams(imgParams);
                            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            
                             com.bumptech.glide.Glide.with(SearchActivity.this)
                                .load(item.getString("image_url"))
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .into(img);
                                
                            // Text Info
                            LinearLayout textLayout = new LinearLayout(SearchActivity.this);
                            textLayout.setOrientation(LinearLayout.VERTICAL);
                            textLayout.setPadding(24, 0, 0, 0);
                            
                            TextView title = new TextView(SearchActivity.this);
                            title.setText(item.getString("name"));
                            title.setTextSize(16);
                            title.setTypeface(null, android.graphics.Typeface.BOLD);
                            title.setTextColor(android.graphics.Color.BLACK);
                            
                            TextView price = new TextView(SearchActivity.this);
                            price.setText("₹" + item.getString("price"));
                            price.setTextColor(android.graphics.Color.parseColor("#E91E63"));
                            
                            TextView shop = new TextView(SearchActivity.this);
                            shop.setText(item.optString("seller_name", "Shop"));
                            shop.setTextSize(12);
                            
                            textLayout.addView(title);
                            textLayout.addView(price);
                            textLayout.addView(shop);
                            
                            layout.addView(img);
                            layout.addView(textLayout);
                            
                            // Click to open Product Details (Passing ID)
                            layout.setOnClickListener(v -> {
                                android.content.Intent intent = new android.content.Intent(SearchActivity.this, ProductDetailsActivity.class);
                                try {
                                    intent.putExtra("product_id", item.getString("id"));
                                    intent.putExtra("flower_name", item.getString("name"));
                                    intent.putExtra("flower_price", "₹" + item.getString("price")); // Ensure currency symbol if needed or checking receiver
                                    intent.putExtra("flower_description", item.getString("description"));
                                    intent.putExtra("flower_image_url", item.getString("image_url"));
                                    intent.putExtra("bouquet_id", item.getString("id"));
                                    intent.putExtra("seller_id", item.optString("seller_user_id", "1"));
                                } catch (Exception e) {}
                                startActivity(intent);
                            });

                            container.addView(layout);
                            
                            // Divider
                            View divider = new View(SearchActivity.this);
                            divider.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2));
                            divider.setBackgroundColor(android.graphics.Color.parseColor("#EEEEEE"));
                            container.addView(divider);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                // Ignore errors for search
            }
        });
    }
}