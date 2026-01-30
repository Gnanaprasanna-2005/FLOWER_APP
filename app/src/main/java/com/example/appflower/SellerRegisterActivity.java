package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SellerRegisterActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private android.net.Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_register);

        ImageView backBtn = findViewById(R.id.backBtn);
        EditText shopNameEt = findViewById(R.id.shopNameEt);
        EditText ownerNameEt = findViewById(R.id.ownerNameEt);
        EditText phoneEt = findViewById(R.id.phoneEt);
        EditText addressEt = findViewById(R.id.addressEt);
        EditText emailEt = findViewById(R.id.emailEt);
        
        Button uploadBtn = findViewById(R.id.uploadBtn);
        Button submitBtn = findViewById(R.id.submitBtn);
        TextView alreadyRegistered = findViewById(R.id.alreadyRegistered);

        backBtn.setOnClickListener(v -> finish());
        alreadyRegistered.setOnClickListener(v -> finish());

        // Modern approach to pick image
        androidx.activity.result.ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
                new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        Toast.makeText(this, "Proof Image Selected!", Toast.LENGTH_SHORT).show();
                        uploadBtn.setText("Image Added");
                    }
                }
        );

        uploadBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            galleryLauncher.launch(intent);
        });

        submitBtn.setOnClickListener(v -> {
            android.util.Log.d("SELLER_REG", "Submit Button Clicked");
            String shopName = shopNameEt.getText().toString().trim();
            String ownerName = ownerNameEt.getText().toString().trim();
            String phone = phoneEt.getText().toString().trim();
            String address = addressEt.getText().toString().trim();
            String email = emailEt.getText().toString().trim();

            if (shopName.isEmpty() || ownerName.isEmpty() || phone.isEmpty() || address.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (imageUri == null) {
                Toast.makeText(this, "Please upload shop proof", Toast.LENGTH_SHORT).show();
                return;
            }

            // API Seller Registration
            java.util.Map<String, String> params = new java.util.HashMap<>();
            params.put("shop_name", shopName);
            params.put("owner_name", ownerName);
            params.put("phone", phone);
            params.put("address", address);
            params.put("email", email);

            ApiClient.postMultipart("auth/register_seller.php", params, "proof_image", imageUri, this, new ApiClient.ApiCallback() {
                 @Override
                 public void onSuccess(String response) {
                     runOnUiThread(() -> {
                         try {
                             org.json.JSONObject jsonResponse = new org.json.JSONObject(response);
                             if ("success".equals(jsonResponse.getString("status"))) {
                                 Toast.makeText(SellerRegisterActivity.this, "Registration Successful! Account pending approval.", Toast.LENGTH_LONG).show();
                                 // Return to Login Screen for Seller
                                 Intent intent = new Intent(SellerRegisterActivity.this, LoginActivity.class);
                                 intent.putExtra("ROLE", "Seller");
                                 intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                 startActivity(intent);
                                 finish();
                             } else {
                                 Toast.makeText(SellerRegisterActivity.this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                             }
                         } catch (org.json.JSONException e) {
                             e.printStackTrace();
                             Toast.makeText(SellerRegisterActivity.this, "Response Error", Toast.LENGTH_SHORT).show();
                         }
                     });
                 }
                 @Override
                 public void onError(String error) {
                     runOnUiThread(() -> {
                         Toast.makeText(SellerRegisterActivity.this, "Registration Failed: " + error, Toast.LENGTH_SHORT).show();
                     });
                 }
            });
        });
    }
}
