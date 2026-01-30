package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import android.widget.EditText;
import android.widget.Toast;


public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Get role and trim any accidental spaces
        String roleFromIntent = getIntent().getStringExtra("ROLE");
        final String role = (roleFromIntent != null) ? roleFromIntent.trim() : "";
        
        Log.d("LOGIN_DEBUG", "Current Role: [" + role + "]");

        TextView roleLabel = findViewById(R.id.roleLabel);
        if (roleLabel != null) {
            roleLabel.setText(role);
        }

        Button loginBtn = findViewById(R.id.loginBtn);
        TextView signUpText = findViewById(R.id.signUpText);
        TextView forgotPasswordText = findViewById(R.id.forgotPasswordText);

        EditText emailInput = findViewById(R.id.usernameEt); 
        EditText passwordInput = findViewById(R.id.passwordEt);

        if (forgotPasswordText != null) {
            forgotPasswordText.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
                startActivity(intent);
            });
        }

        loginBtn.setOnClickListener(v -> {
            String loginIdentifier = emailInput != null ? emailInput.getText().toString().trim() : "";
            String password = passwordInput != null ? passwordInput.getText().toString().trim() : "";

            if (loginIdentifier.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please enter username/email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // API Login Logic
            org.json.JSONObject postData = new org.json.JSONObject();
            try {
                // We send it as 'email' key because the backend expects that, but it now 
                // checks both email and name columns.
                postData.put("email", loginIdentifier);
                postData.put("password", password);
            } catch (org.json.JSONException e) {
                e.printStackTrace();
            }

            ApiClient.post("auth/login.php", postData, new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    runOnUiThread(() -> {
                        try {
                            org.json.JSONObject jsonResponse = new org.json.JSONObject(response);
                            if ("success".equals(jsonResponse.getString("status"))) {
                                String userRole = jsonResponse.optString("role", "");
                                String userId = jsonResponse.optString("user_id", "");
                                String userName = jsonResponse.optString("username", "");
                                if (userName.isEmpty()) userName = jsonResponse.optString("name", "User");
                                
                                String userEmail = jsonResponse.optString("email", loginIdentifier); 
                                String userPhone = jsonResponse.optString("phone", "");

                                // Save session with all user details
                                android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                                android.content.SharedPreferences.Editor editor = prefs.edit();
                                editor.putString("user_id", userId);
                                editor.putString("username", userName);
                                editor.putString("role", userRole);
                                editor.putString("email", userEmail);
                                editor.putString("phone", userPhone);
                                editor.apply();

                                // ENFORCE ROLE CHECK
                                if (!userRole.equalsIgnoreCase(role) && !(role.equalsIgnoreCase("Buyer") && userRole.equalsIgnoreCase("User"))) {
                                    Toast.makeText(LoginActivity.this, "This account is not a " + role + ". Please login with correct role.", Toast.LENGTH_LONG).show();
                                    return;
                                }

                                Toast.makeText(LoginActivity.this, "Login Successful: " + userRole, Toast.LENGTH_SHORT).show();

                                if ("Admin".equalsIgnoreCase(userRole)) {
                                    Intent intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                } else if ("Seller".equalsIgnoreCase(userRole)) {
                                    Intent intent = new Intent(LoginActivity.this, SellerDashboardActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                } else {
                                    // This is User/Buyer
                                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                }
                                finish();
                            } else {
                                Toast.makeText(LoginActivity.this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (org.json.JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(LoginActivity.this, "Response Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        // Fallback for testing if server is down
                        // Master Admin Fallback (works even if server is offline)
                        if (loginIdentifier.equalsIgnoreCase("admin") && password.equals("admin")) {
                             Toast.makeText(LoginActivity.this, "Master Admin Login", Toast.LENGTH_SHORT).show();
                             // Hardcode session for master admin
                             android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                             prefs.edit().putString("user_id", "0").putString("role", "Admin").putString("username", "admin").apply();
                             
                             Intent intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                             startActivity(intent);
                             finish();
                             return;
                        }
                        
                        Toast.makeText(LoginActivity.this, "Login Failed: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        signUpText.setOnClickListener(v -> {
            Intent intent;
            if (role.equalsIgnoreCase("Seller")) {
                intent = new Intent(LoginActivity.this, SellerRegisterActivity.class);
            } else {
                intent = new Intent(LoginActivity.this, RegisterActivity.class);
            }
            intent.putExtra("ROLE", role); // "Buyer" or "Seller"
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }
}