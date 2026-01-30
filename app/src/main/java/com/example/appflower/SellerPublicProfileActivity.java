package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import org.json.JSONObject;

public class SellerPublicProfileActivity extends AppCompatActivity {

    private TextView tvShopName, tvOwner, tvPhone, tvEmail, tvAddress;
    private ImageView imgHeader, imgProof, backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_public_profile);

        // Initialize Views
        tvShopName = findViewById(R.id.tv_profile_shop_name);
        tvOwner = findViewById(R.id.tv_profile_owner);
        tvPhone = findViewById(R.id.tv_profile_phone);
        tvEmail = findViewById(R.id.tv_profile_email);
        tvAddress = findViewById(R.id.tv_profile_address);
        imgHeader = findViewById(R.id.img_shop_header);
        imgProof = findViewById(R.id.img_profile_proof);
        backBtn = findViewById(R.id.back_btn);

        backBtn.setOnClickListener(v -> finish());

        String sellerId = getIntent().getStringExtra("seller_id");
        if (sellerId != null) {
            fetchSellerProfile(sellerId);
        } else {
            Toast.makeText(this, "Seller info missing", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void fetchSellerProfile(String sellerId) {
        ApiClient.get("buyer/get_seller_profile.php?seller_id=" + sellerId, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getString("status").equals("success")) {
                            JSONObject data = json.getJSONObject("data");
                            
                            tvShopName.setText(data.getString("shop_name"));
                            tvOwner.setText("by " + data.getString("owner_name"));
                            tvPhone.setText(data.getString("phone"));
                            tvEmail.setText(data.getString("contact_email"));
                            tvAddress.setText(data.getString("address"));

                            String proofImg = data.getString("proof_image");
                            if (!proofImg.isEmpty()) {
                                String url = ApiClient.getBaseUrl() + proofImg;
                                Glide.with(SellerPublicProfileActivity.this).load(url).into(imgHeader);
                                Glide.with(SellerPublicProfileActivity.this).load(url).into(imgProof);
                            }
                        } else {
                            Toast.makeText(SellerPublicProfileActivity.this, "Error: " + json.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(SellerPublicProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
