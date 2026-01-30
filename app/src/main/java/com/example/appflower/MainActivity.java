package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Standard Navigation items
        View searchBar = findViewById(R.id.search_bar);
        View settingsNav = findViewById(R.id.settings_nav_item);
        View showAll = findViewById(R.id.view_all_categories);
        
        // Bottom Nav Items
        View categoriesNavItem = findViewById(R.id.categories_nav_item);

        View cartNavItem = findViewById(R.id.cart_nav_item);
        
        // Banner/Explore Now
        View exploreNow = findViewById(R.id.banner_explore);
        
        // Category Icons
        View catRoses = findViewById(R.id.cat_roses);
        View catSeasonal = findViewById(R.id.cat_seasonal);
        View catHamper = findViewById(R.id.cat_hamper);
        View catWedding = findViewById(R.id.cat_wedding);

        // Product Cards
        View productRedRoses = findViewById(R.id.product_red_roses);
        View productOrchids = findViewById(R.id.product_orchids);

        // --- NAVIGATION LOGIC ---

        if (searchBar != null) {
            searchBar.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SearchActivity.class)));
        }

        // Location Selection
        View locationSelector = findViewById(R.id.location_selector);
        TextView locationText = findViewById(R.id.location_text);
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String savedLoc = prefs.getString("user_location", "Set your location");
        if (locationText != null) locationText.setText(savedLoc);

        if (locationSelector != null) {
            locationSelector.setOnClickListener(v -> {
                android.widget.EditText input = new android.widget.EditText(this);
                input.setHint("e.g. Chennai, Mumbai, Delhi, Bangalore...");
                input.setPadding(40, 40, 40, 40);
                
                new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Select Your Location")
                    .setMessage("Enter your city name to find nearby florists")
                    .setView(input)
                    .setPositiveButton("Find Florists", (dialog, which) -> {
                        String loc = input.getText().toString().trim();
                        if (!loc.isEmpty()) {
                            // Capitalize first letter for better display
                            String formattedLoc = loc.substring(0, 1).toUpperCase() + loc.substring(1).toLowerCase();
                            
                            prefs.edit().putString("user_location", formattedLoc).apply();
                            if (locationText != null) locationText.setText(formattedLoc);
                            Toast.makeText(this, "🌸 Finding florists in " + formattedLoc + "...", Toast.LENGTH_SHORT).show();
                            
                            // Automatically launch NearbyFloristsActivity after a short delay
                            new android.os.Handler().postDelayed(() -> {
                                startActivity(new Intent(MainActivity.this, NearbyFloristsActivity.class));
                            }, 1000);
                        } else {
                            Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });
        }

        // Update Greeting
        TextView greetingName = findViewById(R.id.greeting_name);
        String username = prefs.getString("username", "User");
        if (greetingName != null) {
            greetingName.setText(username);
        }

        if (settingsNav != null) {
            settingsNav.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
        }

        // Navigation to ShopByOccasionActivity from "Show All" or Categories Footer
        if (showAll != null) {
            showAll.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }

        if (categoriesNavItem != null) {
            categoriesNavItem.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }



        // Navigation to Cart
        if (cartNavItem != null) {
            cartNavItem.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CartActivity.class)));
        }

        // Create a reference for the new shops nav item
        android.view.View shopsNavItem = findViewById(R.id.shops_nav_item);

        // Navigation to Customize Bouquet (Explore Now - AI Generation)
        if (exploreNow != null) {
            exploreNow.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CustomizeBouquetActivity.class)));
        }

        // Navigation to Shop List Activity
        if (shopsNavItem != null) {
            shopsNavItem.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, NearbyFloristsActivity.class)));
        }

        // Category Icon Navigation
        if (catRoses != null) {
            catRoses.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }
        if (catSeasonal != null) {
            catSeasonal.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }
        if (catHamper != null) {
            catHamper.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ShopByOccasionActivity.class)));
        }
        if (catWedding != null) {
            catWedding.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, WeddingListActivity.class)));
        }

        // Notification Button Logic
        View notificationBtn = findViewById(R.id.notification_btn);
        if (notificationBtn != null) {
            notificationBtn.setOnClickListener(v -> {
                // If there's an active request, jump straight to tracking
                checkAndOpenTracking();
            });
        }

        // Product Details Navigation
        if (productRedRoses != null) {
            productRedRoses.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProductDetailsActivity.class);
                intent.putExtra("flower_name", "Red Roses Bouquet");
                intent.putExtra("flower_price", "₹699");
                intent.putExtra("flower_description", "Classic romantic red roses.");
                intent.putExtra("flower_res_id", R.drawable.red_rose);
                intent.putExtra("bouquet_id", "static_1");
                intent.putExtra("seller_id", "1");
                startActivity(intent);
            });
        }

        if (productOrchids != null) {
            productOrchids.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProductDetailsActivity.class);
                intent.putExtra("flower_name", "Enchanting Orchids");
                intent.putExtra("flower_price", "₹1299");
                intent.putExtra("flower_description", "Exotic orchids for a touch of elegance.");
                intent.putExtra("flower_res_id", R.drawable.orchidsflower);
                intent.putExtra("bouquet_id", "static_2");
                intent.putExtra("seller_id", "1");
                startActivity(intent);
            });
        }
    }

    private void checkAndOpenTracking() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        if (userId.isEmpty()) return;

        org.json.JSONObject postData = new org.json.JSONObject();
        try { postData.put("buyer_id", userId); } catch (Exception e) {}

        ApiClient.post("buyer/get_my_ai_requests.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject json = new org.json.JSONObject(response);
                        org.json.JSONArray array = json.getJSONArray("data");
                        if (array.length() > 0) {
                            Intent intent = new Intent(MainActivity.this, AIRequestTrackingActivity.class);
                            intent.putExtra("request_data", array.getJSONObject(0).toString());
                            startActivity(intent);
                        } else {
                            Toast.makeText(MainActivity.this, "No active notifications", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {}
                });
            }
            @Override
            public void onError(String error) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkActiveRequests();
    }

    private void checkActiveRequests() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        if (userId.isEmpty()) {
            Log.d("AI_STATUS", "User ID is empty");
            return;
        }

        Log.d("AI_STATUS", "Checking requests for user: " + userId);
        org.json.JSONObject postData = new org.json.JSONObject();
        try { postData.put("buyer_id", userId); } catch (Exception e) {}

        ApiClient.post("buyer/get_my_ai_requests.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                Log.d("AI_STATUS", "Response: " + response);
                runOnUiThread(() -> {
                    try {
                        org.json.JSONObject json = new org.json.JSONObject(response);
                        if (!"success".equals(json.getString("status"))) {
                            Log.d("AI_STATUS", "Status not success");
                            return;
                        }
                        
                        org.json.JSONArray array = json.getJSONArray("data");
                        if (array.length() > 0) {
                            Log.d("AI_STATUS", "Found " + array.length() + " requests");
                            org.json.JSONObject request = array.getJSONObject(0);
                            updateStatusCard(request);
                        } else {
                            Log.d("AI_STATUS", "No active requests found");
                            findViewById(R.id.ai_status_card).setVisibility(View.GONE);
                            View badge = findViewById(R.id.notification_badge);
                            if (badge != null) badge.setVisibility(View.GONE);
                        }
                    } catch (Exception e) {
                        Log.e("AI_STATUS", "Error parsing", e);
                        findViewById(R.id.ai_status_card).setVisibility(View.GONE);
                    }
                });
            }
            @Override
            public void onError(String error) {
                runOnUiThread(() -> findViewById(R.id.ai_status_card).setVisibility(View.GONE));
            }
        });
    }

    private void updateStatusCard(org.json.JSONObject request) {
        try {
            View card = findViewById(R.id.ai_status_card);
            android.widget.ImageView iv = findViewById(R.id.ai_status_image);
            TextView title = findViewById(R.id.ai_status_title);
            TextView desc = findViewById(R.id.ai_status_desc);
            androidx.appcompat.widget.AppCompatButton btn = findViewById(R.id.ai_status_btn);

            View dot = findViewById(R.id.ai_status_dot);
            View badge = findViewById(R.id.notification_badge);
            card.setVisibility(View.VISIBLE);
            
            String status = request.getString("status");
            String img = request.getString("image_url");
            String sellerName = request.optString("seller_name", "a florist");

            com.bumptech.glide.Glide.with(this).load(img).into(iv);

            if (status.equals("Pending")) {
                title.setText("Request Processing...");
                desc.setText("Waiting for " + sellerName + " to quote price");
                btn.setText("Track");
                if (badge != null) badge.setVisibility(View.GONE);
                
                btn.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, AIRequestTrackingActivity.class);
                    intent.putExtra("request_data", request.toString());
                    startActivity(intent);
                });
                card.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, AIRequestTrackingActivity.class);
                    intent.putExtra("request_data", request.toString());
                    startActivity(intent);
                });
                
                // Show pulsating dot for 'Live' feel
                if (dot != null) {
                    dot.setVisibility(View.VISIBLE);
                    android.view.animation.Animation pulse = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.pulse);
                    dot.startAnimation(pulse);
                }
            } else if (status.equals("Quoted")) {
                title.setText("🏷️ Quotation Received!");
                desc.setText(sellerName + " quoted ₹" + request.getString("quoted_price"));
                btn.setText("Decision");
                if (badge != null) badge.setVisibility(View.VISIBLE); // ALERT USER VIA BADGE
                
                btn.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, AIRequestTrackingActivity.class);
                    intent.putExtra("request_data", request.toString());
                    startActivity(intent);
                });
                card.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, AIRequestTrackingActivity.class);
                    intent.putExtra("request_data", request.toString());
                    startActivity(intent);
                });
                if (dot != null) dot.clearAnimation();
                if (dot != null) dot.setVisibility(View.GONE);
            }
        } catch (Exception e) {}
    }

    private void showQuotationDialog(org.json.JSONObject quote) {
        try {
            String requestId = quote.getString("id");
            String sellerName = quote.optString("seller_name", "Florist");
            String price = quote.getString("quoted_price");

            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("🏷️ New Quotation Received!")
                .setMessage(sellerName + " has quoted ₹" + price + " for your AI Bouquet.\n\nWould you like to proceed?")
                .setPositiveButton("Accept", (dialog, which) -> handleQuoteAction(requestId, "Accepted", quote))
                .setNegativeButton("Reject & Try Another Seller", (dialog, which) -> handleQuoteAction(requestId, "Rejected", quote))
                .setNeutralButton("Later", null)
                .show();
        } catch (Exception e) {}
    }

    private void handleQuoteAction(String requestId, String action, org.json.JSONObject quote) {
        org.json.JSONObject postData = new org.json.JSONObject();
        try {
            postData.put("request_id", requestId);
            postData.put("action", action);
        } catch (Exception e) {}

        ApiClient.post("buyer/handle_ai_quotation.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    if (action.equals("Accepted")) {
                        try {
                            Intent intent = new Intent(MainActivity.this, DeliveryDetailsActivity.class);
                            intent.putExtra("custom_bouquet_id", requestId);
                            intent.putExtra("total_price", quote.getString("quoted_price"));
                            intent.putExtra("seller_id", quote.getString("seller_id"));
                            startActivity(intent);
                        } catch (Exception e) {}
                    } else {
                        try {
                            Toast.makeText(MainActivity.this, "Finding other sellers for your bouquet...", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(MainActivity.this, SelectFloristActivity.class);
                            intent.putExtra("image_url", quote.getString("image_url"));
                            intent.putExtra("description", quote.getString("description"));
                            intent.putExtra("original_prompt", quote.getString("prompt"));
                            startActivity(intent);
                        } catch (Exception e) {}
                    }
                    checkActiveRequests(); // Update card after action
                });
            }
            @Override
            public void onError(String error) {}
        });
    }
}