package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NearbyFloristsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private static final Map<String, double[]> CITY_COORDINATES = new HashMap<>();
    
    static {
        // Major Indian cities coordinates (latitude, longitude)
        CITY_COORDINATES.put("chennai", new double[]{13.0827, 80.2707});
        CITY_COORDINATES.put("mumbai", new double[]{19.0760, 72.8777});
        CITY_COORDINATES.put("delhi", new double[]{28.7041, 77.1025});
        CITY_COORDINATES.put("bangalore", new double[]{12.9716, 77.5946});
        CITY_COORDINATES.put("bengaluru", new double[]{12.9716, 77.5946});
        CITY_COORDINATES.put("hyderabad", new double[]{17.3850, 78.4867});
        CITY_COORDINATES.put("kolkata", new double[]{22.5726, 88.3639});
        CITY_COORDINATES.put("pune", new double[]{18.5204, 73.8567});
        CITY_COORDINATES.put("ahmedabad", new double[]{23.0225, 72.5714});
        CITY_COORDINATES.put("jaipur", new double[]{26.9124, 75.7873});
        CITY_COORDINATES.put("lucknow", new double[]{26.8467, 80.9462});
        CITY_COORDINATES.put("kanpur", new double[]{26.4499, 80.3319});
        CITY_COORDINATES.put("nagpur", new double[]{21.1458, 79.0882});
        CITY_COORDINATES.put("indore", new double[]{22.7196, 75.8577});
        CITY_COORDINATES.put("thane", new double[]{19.2183, 72.9781});
        CITY_COORDINATES.put("bhopal", new double[]{23.2599, 77.4126});
        CITY_COORDINATES.put("visakhapatnam", new double[]{17.6868, 83.2185});
        CITY_COORDINATES.put("pimpri-chinchwad", new double[]{18.6298, 73.7997});
        CITY_COORDINATES.put("patna", new double[]{25.5941, 85.1376});
        CITY_COORDINATES.put("vadodara", new double[]{22.3072, 73.1812});
        CITY_COORDINATES.put("ghaziabad", new double[]{28.6692, 77.4538});
        CITY_COORDINATES.put("ludhiana", new double[]{30.9010, 75.8573});
        CITY_COORDINATES.put("agra", new double[]{27.1767, 78.0081});
        CITY_COORDINATES.put("nashik", new double[]{19.9975, 73.7898});
        CITY_COORDINATES.put("faridabad", new double[]{28.4089, 77.3178});
        CITY_COORDINATES.put("meerut", new double[]{28.9845, 77.7064});
        CITY_COORDINATES.put("rajkot", new double[]{22.3039, 70.8022});
        CITY_COORDINATES.put("kalyan-dombivali", new double[]{19.2403, 73.1305});
        CITY_COORDINATES.put("vasai-virar", new double[]{19.4612, 72.7985});
        CITY_COORDINATES.put("varanasi", new double[]{25.3176, 82.9739});
        CITY_COORDINATES.put("srinagar", new double[]{34.0837, 74.7973});
        CITY_COORDINATES.put("aurangabad", new double[]{19.8762, 75.3433});
        CITY_COORDINATES.put("dhanbad", new double[]{23.7957, 86.4304});
        CITY_COORDINATES.put("amritsar", new double[]{31.6340, 74.8723});
        CITY_COORDINATES.put("navi mumbai", new double[]{19.0330, 73.0297});
        CITY_COORDINATES.put("allahabad", new double[]{25.4358, 81.8463});
        CITY_COORDINATES.put("prayagraj", new double[]{25.4358, 81.8463});
        CITY_COORDINATES.put("ranchi", new double[]{23.3441, 85.3096});
        CITY_COORDINATES.put("howrah", new double[]{22.5958, 88.2636});
        CITY_COORDINATES.put("coimbatore", new double[]{11.0168, 76.9558});
        CITY_COORDINATES.put("jabalpur", new double[]{23.1815, 79.9864});
        CITY_COORDINATES.put("gwalior", new double[]{26.2183, 78.1828});
        CITY_COORDINATES.put("vijayawada", new double[]{16.5062, 80.6480});
        CITY_COORDINATES.put("jodhpur", new double[]{26.2389, 73.0243});
        CITY_COORDINATES.put("madurai", new double[]{9.9252, 78.1198});
        CITY_COORDINATES.put("raipur", new double[]{21.2514, 81.6296});
        CITY_COORDINATES.put("kota", new double[]{25.2138, 75.8648});
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nearby_florists);

        ImageView backBtn = findViewById(R.id.back_btn);
        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        // Display the selected location
        TextView locationHeader = findViewById(R.id.location_header);
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userLocation = prefs.getString("user_location", "Set your location");
        if (locationHeader != null) {
            locationHeader.setText("Florists near " + userLocation);
        }

        // Change Location Button
        TextView changeLocationBtn = findViewById(R.id.change_location_btn);
        if (changeLocationBtn != null) {
            changeLocationBtn.setOnClickListener(v -> showChangeLocationDialog());
        }

        recyclerView = findViewById(R.id.recycler_florists_main);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            fetchNearbyFlorists();
        }
    }

    /**
     * Show dialog to change location
     */
    private void showChangeLocationDialog() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String currentLocation = prefs.getString("user_location", "Chennai");
        
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("e.g. Chennai, Mumbai, Delhi, Bangalore...");
        input.setText(currentLocation);
        input.setPadding(40, 40, 40, 40);
        input.setSelection(currentLocation.length()); // Place cursor at end
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Change Location")
            .setMessage("Enter your city name to find nearby florists")
            .setView(input)
            .setPositiveButton("Update", (dialog, which) -> {
                String newLocation = input.getText().toString().trim();
                if (!newLocation.isEmpty() && !newLocation.equals(currentLocation)) {
                    // Capitalize first letter for better display
                    String formattedLoc = newLocation.substring(0, 1).toUpperCase() + 
                                         newLocation.substring(1).toLowerCase();
                    
                    prefs.edit().putString("user_location", formattedLoc).apply();
                    
                    // Update header
                    TextView locationHeader = findViewById(R.id.location_header);
                    if (locationHeader != null) {
                        locationHeader.setText("Florists near " + formattedLoc);
                    }
                    
                    android.widget.Toast.makeText(this, 
                        "🌸 Updating results for " + formattedLoc + "...", 
                        android.widget.Toast.LENGTH_SHORT).show();
                    
                    // Refresh the list
                    fetchNearbyFlorists();
                } else if (newLocation.isEmpty()) {
                    android.widget.Toast.makeText(this, 
                        "Please enter a city name", 
                        android.widget.Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void fetchNearbyFlorists() {
        android.view.View loadingBar = findViewById(R.id.loading_bar);
        if (loadingBar != null) loadingBar.setVisibility(android.view.View.VISIBLE);

        // Get user's selected location
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userLocation = prefs.getString("user_location", "Chennai");
        
        // Convert city name to coordinates
        double[] coordinates = getCoordinatesForCity(userLocation);
        double latitude = coordinates[0];
        double longitude = coordinates[1];

        JSONObject postData = new JSONObject();
        try {
            postData.put("latitude", latitude);
            postData.put("longitude", longitude);
            postData.put("location", userLocation);
        } catch (Exception e) {}

        ApiClient.post("buyer/get_nearby_florists.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    if (loadingBar != null) loadingBar.setVisibility(android.view.View.GONE);
                    try {
                        JSONObject jsonObj = new JSONObject(response);
                        if (!jsonObj.has("data")) {
                             android.widget.Toast.makeText(NearbyFloristsActivity.this, "API Error: No data found", android.widget.Toast.LENGTH_LONG).show();
                             return;
                        }
                        JSONArray jsonArray = jsonObj.getJSONArray("data");
                        
                        List<FloristAdapter.Florist> list = new ArrayList<>();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);
                            // Use shop_image from API (beautiful flower shop images)
                            list.add(new FloristAdapter.Florist(
                                obj.optString("id", "0"),
                                obj.optString("seller_name", "Local Florist"),
                                obj.optString("distance", "2.5") + " km",
                                obj.optString("rating", "4.8"),
                                obj.optString("shop_image", "https://images.unsplash.com/photo-1490750967868-88aa4486c946?w=400&h=300&fit=crop") 
                            ));
                        }
                        
                        if (list.size() == 0) {
                            android.widget.Toast.makeText(NearbyFloristsActivity.this, "No approved florists found yet.", android.widget.Toast.LENGTH_LONG).show();
                        }
                        recyclerView.setAdapter(new FloristAdapter(list, f -> {
                             // Navigate to Shop Menu (Swiggy Style)
                             android.content.Intent intent = new android.content.Intent(NearbyFloristsActivity.this, ShopMenuActivity.class);
                             intent.putExtra("shop_id", f.id);
                             intent.putExtra("shop_name", f.name);
                             startActivity(intent);
                        }));
                    } catch (Exception e) { 
                        e.printStackTrace();
                        android.widget.Toast.makeText(NearbyFloristsActivity.this, "Parsing error: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            }
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    android.view.View lb = findViewById(R.id.loading_bar);
                    if (lb != null) lb.setVisibility(android.view.View.GONE);
                    android.widget.Toast.makeText(NearbyFloristsActivity.this, "Network Error: " + error, android.widget.Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    /**
     * Get coordinates for a given city name
     * @param cityName The name of the city
     * @return Array containing [latitude, longitude]
     */
    private double[] getCoordinatesForCity(String cityName) {
        if (cityName == null || cityName.isEmpty()) {
            return new double[]{13.0827, 80.2707}; // Default to Chennai
        }
        
        String normalizedCity = cityName.toLowerCase().trim();
        
        // Check if city exists in our mapping
        if (CITY_COORDINATES.containsKey(normalizedCity)) {
            return CITY_COORDINATES.get(normalizedCity);
        }
        
        // If not found, default to Chennai and show a toast
        runOnUiThread(() -> {
            android.widget.Toast.makeText(this, 
                "Location '" + cityName + "' not found. Showing results for Chennai.", 
                android.widget.Toast.LENGTH_SHORT).show();
        });
        
        return new double[]{13.0827, 80.2707}; // Default to Chennai
    }
}