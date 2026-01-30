package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class EditPhoneActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_phone);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton saveBtn = findViewById(R.id.save_btn);
        AppCompatButton cancelBtn = findViewById(R.id.cancel_btn);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (cancelBtn != null) {
            cancelBtn.setOnClickListener(v -> finish());
        }

        if (saveBtn != null) {
            saveBtn.setOnClickListener(v -> {
                android.widget.EditText phoneEt = findViewById(R.id.phone_edit_text);
                String newPhone = phoneEt.getText().toString().trim();
                
                if (newPhone.isEmpty()) {
                    android.widget.Toast.makeText(this, "Please enter a phone number", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                if (newPhone.length() != 10 || !android.text.TextUtils.isDigitsOnly(newPhone)) {
                    android.widget.Toast.makeText(this, "Mobile number must be exactly 10 digits", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                String userId = prefs.getString("user_id", "");

                org.json.JSONObject postData = new org.json.JSONObject();
                try {
                    postData.put("user_id", userId);
                    postData.put("field", "phone");
                    postData.put("value", newPhone);
                } catch (Exception e) {}

                ApiClient.post("auth/update_profile.php", postData, new ApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        runOnUiThread(() -> {
                            prefs.edit().putString("phone", newPhone).apply();
                            android.widget.Toast.makeText(EditPhoneActivity.this, "Phone Number updated successfully!", android.widget.Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> android.widget.Toast.makeText(EditPhoneActivity.this, "Update failed: " + error, android.widget.Toast.LENGTH_SHORT).show());
                    }
                });
            });
        }
    }
}