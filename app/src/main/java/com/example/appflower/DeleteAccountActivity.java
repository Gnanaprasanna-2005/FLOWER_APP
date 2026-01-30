package com.example.appflower;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import org.json.JSONException;
import org.json.JSONObject;

public class DeleteAccountActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_account);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton deleteAccountButton = findViewById(R.id.delete_account_button);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (deleteAccountButton != null) {
            deleteAccountButton.setOnClickListener(v -> showDeleteConfirmationDialog());
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAccount() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");

        if (userId.isEmpty()) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject postData = new JSONObject();
        try {
            postData.put("user_id", userId);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        ApiClient.post("auth/delete_account.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if ("success".equals(jsonResponse.getString("status"))) {
                            // Clear session and navigate to role selection
                            prefs.edit().clear().apply();
                            Intent intent = new Intent(DeleteAccountActivity.this, RoleSelectionActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                            Toast.makeText(DeleteAccountActivity.this, "Account deleted successfully.", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(DeleteAccountActivity.this, "Failed to delete account: " + jsonResponse.optString("message", "Unknown error"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(DeleteAccountActivity.this, "Error parsing response.", Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(DeleteAccountActivity.this, "Network error: " + error, Toast.LENGTH_LONG).show());
            }
        });
    }
}
