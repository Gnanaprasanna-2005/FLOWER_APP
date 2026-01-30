package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class ForgotPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        ImageView backBtn = findViewById(R.id.back_btn);
        EditText emailEt = findViewById(R.id.emailEt);
        AppCompatButton sendResetLinkBtn = findViewById(R.id.sendResetLinkBtn);
        TextView backToLoginText = findViewById(R.id.backToLoginText);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (backToLoginText != null) {
            backToLoginText.setOnClickListener(v -> finish());
        }

        if (sendResetLinkBtn != null) {
            sendResetLinkBtn.setOnClickListener(v -> {
                String email = emailEt.getText().toString().trim();
                
                if (email.isEmpty()) {
                    Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Send password reset email
                sendPasswordResetEmail(email);
            });
        }
    }

    private void sendPasswordResetEmail(String email) {
        // Generate a simple reset code
        String resetCode = String.valueOf((int)(Math.random() * 900000) + 100000);
        
        // Save reset code to SharedPreferences
        android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        prefs.edit()
            .putString("reset_code_" + email, resetCode)
            .putLong("reset_code_time_" + email, System.currentTimeMillis())
            .apply();

        // Show a Success Dialog with the code (since we are in mock/demo mode)
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Reset Code Sent");
        builder.setMessage("For demo purposes, your reset code is: " + resetCode + "\n\nIn a live app, this would be sent to your email inbox.");
        builder.setPositiveButton("Proceed", (dialog, which) -> {
            // Navigate to reset password screen
            Intent intent = new Intent(this, ResetPasswordActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
            finish();
        });
        builder.setCancelable(false);
        builder.show();

        // Also try to open email app as a fallback/simulation
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.setType("message/rfc822");
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Bloomify - Password Reset Request");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Your password reset code is: " + resetCode);
            startActivity(Intent.createChooser(emailIntent, "Send password reset email"));
        } catch (Exception ignored) {}
    }
}
