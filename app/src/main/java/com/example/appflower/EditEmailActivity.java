package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class EditEmailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_email);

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
                android.widget.EditText emailEt = findViewById(R.id.email_edit_text);
                String newEmail = emailEt.getText().toString().trim();
                
                if (newEmail.isEmpty()) {
                    android.widget.Toast.makeText(this, "Please enter an email", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                    android.widget.Toast.makeText(this, "Invalid email format", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                String userId = prefs.getString("user_id", "");

                org.json.JSONObject postData = new org.json.JSONObject();
                try {
                    postData.put("user_id", userId);
                    postData.put("field", "email");
                    postData.put("value", newEmail);
                } catch (Exception e) {}

                ApiClient.post("auth/update_profile.php", postData, new ApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        runOnUiThread(() -> {
                            prefs.edit().putString("email", newEmail).apply();
                            android.widget.Toast.makeText(EditEmailActivity.this, "Email updated successfully!", android.widget.Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> android.widget.Toast.makeText(EditEmailActivity.this, "Update failed: " + error, android.widget.Toast.LENGTH_SHORT).show());
                    }
                });
            });
        }
    }
}