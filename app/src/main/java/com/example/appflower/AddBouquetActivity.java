package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import android.net.Uri;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class AddBouquetActivity extends AppCompatActivity {
    
    private ActivityResultLauncher<String> selectImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_bouquet);

        ImageView closeBtn = findViewById(R.id.close_btn);
        AppCompatButton saveBtn = findViewById(R.id.save_btn);
        AppCompatButton uploadBtn = findViewById(R.id.upload_btn);
        
        EditText etName = findViewById(R.id.et_bouquet_name);
        EditText etDesc = findViewById(R.id.et_description);
        EditText etPrice = findViewById(R.id.et_price);
        Spinner spinner = findViewById(R.id.category_spinner);
        
        final String[] selectedImageUri = {null};

        // Initialize Gallery Launcher
        selectImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri[0] = uri.toString();
                    Toast.makeText(this, "Image Selected!", Toast.LENGTH_SHORT).show();
                }
            }
        );

        if (uploadBtn != null) {
            uploadBtn.setOnClickListener(v -> selectImageLauncher.launch("image/*"));
        }

        if (closeBtn != null) {
            closeBtn.setOnClickListener(v -> finish());
        }

        if (saveBtn != null) {
            saveBtn.setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String desc = etDesc.getText().toString().trim();
                String price = etPrice.getText().toString().trim();
                String category = spinner.getSelectedItem() != null ? spinner.getSelectedItem().toString() : "Uncategorized";

                if (name.isEmpty() || price.isEmpty()) {
                    Toast.makeText(this, "Please enter name and price", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (selectedImageUri[0] == null) {
                    Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Get Seller ID from Session
                android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                String userId = prefs.getString("user_id", "");
                
                if (userId.isEmpty()) {
                    Toast.makeText(this, "Session Expired. Please Login Again.", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                    return;
                }

                // Prepare Data
                java.util.Map<String, String> params = new java.util.HashMap<>();
                params.put("seller_id", userId);
                params.put("name", name);
                params.put("description", desc);
                params.put("price", price);
                params.put("category", category);

                // Send to Backend
                Uri imageUri = Uri.parse(selectedImageUri[0]);
                
                ApiClient.postMultipart("bouquet/add_bouquet.php", params, "image", imageUri, this, new ApiClient.ApiCallback() {
                     @Override
                     public void onSuccess(String response) {
                         runOnUiThread(() -> {
                             try {
                                 org.json.JSONObject jsonResponse = new org.json.JSONObject(response);
                                 if ("success".equals(jsonResponse.getString("status"))) {
                                     Toast.makeText(AddBouquetActivity.this, "Bouquet Added Successfully!", Toast.LENGTH_SHORT).show();
                                     startActivity(new Intent(AddBouquetActivity.this, SellerBouquetsActivity.class));
                                     finish();
                                 } else {
                                     Toast.makeText(AddBouquetActivity.this, "Error: " + jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                                 }
                             } catch (org.json.JSONException e) {
                                 e.printStackTrace();
                                 Toast.makeText(AddBouquetActivity.this, "Server Error: " + response, Toast.LENGTH_LONG).show();
                             }
                         });
                     }

                     @Override
                     public void onError(String error) {
                         runOnUiThread(() -> {
                             Toast.makeText(AddBouquetActivity.this, "Failed: " + error, Toast.LENGTH_SHORT).show();
                         });
                     }
                });
            });
        }

        // Footer Navigation items
        View navHome = findViewById(R.id.nav_home);
        View navOrders = findViewById(R.id.nav_orders);
        View navProfile = findViewById(R.id.nav_profile);

        // --- FOOTER NAVIGATION LOGIC ---

        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                startActivity(new Intent(this, SellerDashboardActivity.class));
                finish();
            });
        }

        if (navOrders != null) {
            navOrders.setOnClickListener(v -> {
                startActivity(new Intent(this, SellerOrdersActivity.class));
                finish();
            });
        }

        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                startActivity(new Intent(this, SellerProfileActivity.class));
                finish();
            });
        }
    }
}