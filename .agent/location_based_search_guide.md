# Location-Based Nearby Florist Search - Implementation Guide

## Overview
This document explains how the location-based nearby florist search feature works in your Flower App.

## How It Works

### 1. **User Selects Location (MainActivity)**
When a user opens the app, they can set their location:

- **Location Selector**: Click on the location selector in the header
- **Enter City Name**: A dialog appears where users can enter their city name (e.g., "Chennai", "Mumbai", "Delhi")
- **Save Location**: The location is saved in SharedPreferences as `user_location`
- **Auto-Navigate**: After saving, the app automatically navigates to `NearbyFloristsActivity` after 1 second

**Code Location**: `MainActivity.java` (lines 46-76)

```java
// Location Selection
View locationSelector = findViewById(R.id.location_selector);
TextView locationText = findViewById(R.id.location_text);
android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
String savedLoc = prefs.getString("user_location", "Set your location");
if (locationText != null) locationText.setText(savedLoc);

if (locationSelector != null) {
    locationSelector.setOnClickListener(v -> {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Enter City Name (e.g. Chennai)");
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Change Location")
            .setView(input)
            .setPositiveButton("Save", (dialog, which) -> {
                String loc = input.getText().toString().trim();
                if (!loc.isEmpty()) {
                    prefs.edit().putString("user_location", loc).apply();
                    if (locationText != null) locationText.setText(loc);
                    Toast.makeText(this, "Location set. Finding shops in " + loc + "...", Toast.LENGTH_SHORT).show();
                    
                    // Automatically launch NearbyFloristsActivity
                    new android.os.Handler().postDelayed(() -> {
                        startActivity(new Intent(MainActivity.this, NearbyFloristsActivity.class));
                    }, 1000);
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    });
}
```

### 2. **City Name to Coordinates Conversion (NearbyFloristsActivity)**

The app maintains a mapping of 47+ major Indian cities to their GPS coordinates:

**Supported Cities Include**:
- Chennai, Mumbai, Delhi, Bangalore, Hyderabad, Kolkata
- Pune, Ahmedabad, Jaipur, Lucknow, Kanpur, Nagpur
- Indore, Thane, Bhopal, Visakhapatnam, Patna, Vadodara
- And 30+ more cities...

**How It Works**:
1. Retrieves the saved location from SharedPreferences
2. Normalizes the city name (converts to lowercase and trims whitespace)
3. Looks up coordinates in the `CITY_COORDINATES` HashMap
4. If city not found, defaults to Chennai (13.0827, 80.2707) and shows a toast message

**Code Location**: `NearbyFloristsActivity.java`

```java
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
```

### 3. **API Call to Backend**

The app sends the coordinates to the backend API:

**Endpoint**: `buyer/get_nearby_florists.php`

**Request Body**:
```json
{
  "latitude": 13.0827,
  "longitude": 80.2707,
  "location": "Chennai"
}
```

**Code Location**: `NearbyFloristsActivity.java` (fetchNearbyFlorists method)

```java
private void fetchNearbyFlorists() {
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
        // Handle response...
    });
}
```

### 4. **Backend Processing (PHP)**

The backend uses the **Haversine formula** to calculate distances:

**File**: `flower_app_backend/buyer/get_nearby_florists.php`

**Logic**:
1. Receives latitude and longitude from the request
2. Queries the database for approved sellers
3. Calculates distance using the Haversine formula (in kilometers)
4. Filters sellers within 50 km radius
5. Orders results by distance (closest first)
6. Returns JSON response with seller data including distance

**Key SQL Query**:
```sql
SELECT s.*, u.name as seller_name, 
    (6371 * acos(cos(radians($user_lat)) * cos(radians(s.latitude)) * 
    cos(radians(s.longitude) - radians($user_lng)) + 
    sin(radians($user_lat)) * sin(radians(s.latitude)))) AS distance 
FROM sellers s 
JOIN users u ON s.user_id = u.id 
WHERE s.is_approved = 1 
HAVING distance < 50 
ORDER BY distance ASC
```

**Response Format**:
```json
{
  "status": "success",
  "data": [
    {
      "id": "1",
      "seller_name": "GNANA PRASANNA RAVILLA",
      "distance": "2.5",
      "rating": "4.8",
      "proof_image": "uploads/shop_proof_123.jpg"
    }
  ]
}
```

### 5. **Display Results**

The app displays the nearby florists in a RecyclerView:

- Shows florist name, distance, and rating
- Displays shop proof image
- Clicking on a florist navigates to their shop menu
- Header shows "Florists near [City Name]"

**Code Location**: `NearbyFloristsActivity.java` (onSuccess callback)

```java
@Override
public void onSuccess(String response) {
    runOnUiThread(() -> {
        try {
            JSONObject jsonObj = new JSONObject(response);
            JSONArray jsonArray = jsonObj.getJSONArray("data");
            
            List<FloristAdapter.Florist> list = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                list.add(new FloristAdapter.Florist(
                    obj.optString("id", "0"),
                    obj.optString("seller_name", "Local Florist"),
                    obj.optString("distance", "2.5") + " km",
                    obj.optString("rating", "4.8"),
                    ApiClient.getBaseUrl() + obj.optString("proof_image", "") 
                ));
            }
            
            recyclerView.setAdapter(new FloristAdapter(list, f -> {
                // Navigate to Shop Menu
                android.content.Intent intent = new android.content.Intent(
                    NearbyFloristsActivity.this, ShopMenuActivity.class);
                intent.putExtra("shop_id", f.id);
                intent.putExtra("shop_name", f.name);
                startActivity(intent);
            }));
        } catch (Exception e) { 
            // Handle error
        }
    });
}
```

## User Flow Summary

1. **User opens app** → Sees saved location or "Set your location"
2. **User clicks location selector** → Dialog appears
3. **User enters city name** (e.g., "Mumbai") → Clicks "Save"
4. **Location is saved** → Toast shows "Location set. Finding shops in Mumbai..."
5. **App auto-navigates** → Opens NearbyFloristsActivity after 1 second
6. **City name converted to coordinates** → Mumbai = (19.0760, 72.8777)
7. **API call sent** → Backend receives coordinates
8. **Backend calculates distances** → Using Haversine formula
9. **Results filtered** → Only sellers within 50 km
10. **Results displayed** → Sorted by distance, closest first
11. **User clicks florist** → Opens shop menu to browse bouquets

## Adding More Cities

To add support for more cities, update the `CITY_COORDINATES` HashMap in `NearbyFloristsActivity.java`:

```java
static {
    // Add new cities here
    CITY_COORDINATES.put("yourcity", new double[]{latitude, longitude});
}
```

## Database Requirements

The `sellers` table must have:
- `latitude` (DECIMAL) - Seller's latitude
- `longitude` (DECIMAL) - Seller's longitude
- `is_approved` (TINYINT) - Approval status (1 = approved)

## Testing

1. **Test with supported city**: Enter "Mumbai" → Should show florists near Mumbai
2. **Test with unsupported city**: Enter "RandomCity" → Should default to Chennai with toast message
3. **Test with no location**: Don't set location → Should use default Chennai
4. **Test navigation**: Click on a florist → Should open their shop menu

## Troubleshooting

**Issue**: No florists showing
- **Solution**: Check if sellers in database have `is_approved = 1` and valid coordinates

**Issue**: Wrong location results
- **Solution**: Verify city name spelling matches the HashMap keys (all lowercase)

**Issue**: "Location not found" toast
- **Solution**: Add the city to `CITY_COORDINATES` HashMap or use a supported city

**Issue**: API error
- **Solution**: Check backend server is running and database connection is working
