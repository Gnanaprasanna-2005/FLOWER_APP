package com.example.appflower;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import org.json.JSONException;
import org.json.JSONObject;

public class VerifyAccountActivity extends AppCompatActivity {

    private TextView verificationStatusText;
    private AppCompatButton resendEmailButton;
    private ImageView statusIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_account);

        ImageView backBtn = findViewById(R.id.back_btn);
        verificationStatusText = findViewById(R.id.verification_status_text);
        resendEmailButton = findViewById(R.id.resend_email_button);
        statusIcon = findViewById(R.id.status_icon);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        resendEmailButton.setOnClickListener(v -> resendVerificationEmail());

        checkVerificationStatus();
    }

    private void checkVerificationStatus() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");

        if (userId.isEmpty()) {
            updateUI("Error: User not logged in.", false);
            return;
        }

        JSONObject postData = new JSONObject();
        try {
            postData.put("user_id", userId);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        ApiClient.post("auth/check_verification.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if ("success".equals(jsonResponse.getString("status"))) {
                            boolean isVerified = jsonResponse.getBoolean("is_verified");
                            if (isVerified) {
                                updateUI("Your account is verified!", true);
                            } else {
                                updateUI("Your account is not yet verified. Please check your email for a verification link.", false);
                            }
                        } else {
                            updateUI("Failed to get verification status: " + jsonResponse.optString("message", "Unknown error"), false);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        updateUI("Error parsing response.", false);
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> updateUI("Network error: " + error, false));
            }
        });
    }

    private void resendVerificationEmail() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        String userEmail = prefs.getString("email", "");

        if (userId.isEmpty() || userEmail.isEmpty()) {
            Toast.makeText(this, "User information missing. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject postData = new JSONObject();
        try {
            postData.put("user_id", userId);
            postData.put("email", userEmail);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        ApiClient.post("auth/resend_verification.php", postData, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if ("success".equals(jsonResponse.getString("status"))) {
                            Toast.makeText(VerifyAccountActivity.this, "Verification email sent! Please check your inbox.", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(VerifyAccountActivity.this, "Failed to resend email: " + jsonResponse.optString("message", "Unknown error"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(VerifyAccountActivity.this, "Error parsing resend response.", Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(VerifyAccountActivity.this, "Network error: " + error, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void updateUI(String statusMessage, boolean isVerified) {
        verificationStatusText.setText(statusMessage);
        if (isVerified) {
            statusIcon.setImageResource(R.drawable.ic_verified);
            statusIcon.setColorFilter(getResources().getColor(android.R.color.holo_green_dark));
            resendEmailButton.setVisibility(View.GONE);
        } else {
            statusIcon.setImageResource(R.drawable.ic_unverified);
            statusIcon.setColorFilter(getResources().getColor(android.R.color.holo_red_dark));
            resendEmailButton.setVisibility(View.VISIBLE);
        }
    }
}
