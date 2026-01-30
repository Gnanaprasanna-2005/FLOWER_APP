package com.example.appflower;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.regex.Pattern;

public class EditNameActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_name);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton saveBtn = findViewById(R.id.save_btn);
        AppCompatButton cancelBtn = findViewById(R.id.cancel_btn);
        EditText nameEt = findViewById(R.id.name_edit_text);

        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        nameEt.setText(prefs.getString("username", ""));

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (cancelBtn != null) {
            cancelBtn.setOnClickListener(v -> finish());
        }

        if (saveBtn != null) {
            saveBtn.setOnClickListener(v -> {
                String newName = nameEt.getText().toString().trim();

                if (newName.isEmpty()) {
                    Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Pattern.matches("^[a-zA-Z\\s]+$", newName)) {
                    Toast.makeText(this, "Name must contain letters only", Toast.LENGTH_SHORT).show();
                    return;
                }

                String userId = prefs.getString("user_id", "");

                org.json.JSONObject postData = new org.json.JSONObject();
                try {
                    postData.put("user_id", userId);
                    postData.put("field", "username");
                    postData.put("value", newName);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                ApiClient.post("auth/update_profile.php", postData, new ApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        runOnUiThread(() -> {
                            prefs.edit().putString("username", newName).apply();
                            Toast.makeText(EditNameActivity.this, "Name updated successfully!", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> Toast.makeText(EditNameActivity.this, "Update failed: " + error, Toast.LENGTH_SHORT).show());
                    }
                });
            });
        }
    }
}
