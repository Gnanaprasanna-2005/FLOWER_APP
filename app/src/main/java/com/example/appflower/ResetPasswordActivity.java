package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class ResetPasswordActivity extends AppCompatActivity {
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        userEmail = getIntent().getStringExtra("email");

        ImageView backBtn = findViewById(R.id.back_btn);
        EditText resetCodeEt = findViewById(R.id.resetCodeEt);
        EditText newPasswordEt = findViewById(R.id.newPasswordEt);
        EditText confirmPasswordEt = findViewById(R.id.confirmPasswordEt);
        AppCompatButton resetPasswordBtn = findViewById(R.id.resetPasswordBtn);
        TextView resendCodeText = findViewById(R.id.resendCodeText);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (resendCodeText != null) {
            resendCodeText.setOnClickListener(v -> {
                // Go back to forgot password to resend code
                Intent intent = new Intent(this, ForgotPasswordActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (resetPasswordBtn != null) {
            resetPasswordBtn.setOnClickListener(v -> {
                String resetCode = resetCodeEt.getText().toString().trim();
                String newPassword = newPasswordEt.getText().toString().trim();
                String confirmPassword = confirmPasswordEt.getText().toString().trim();

                if (resetCode.isEmpty()) {
                    Toast.makeText(this, "Please enter the reset code", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPassword.isEmpty()) {
                    Toast.makeText(this, "Please enter a new password", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPassword.length() < 6) {
                    Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!newPassword.equals(confirmPassword)) {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Verify reset code
                android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                String savedCode = prefs.getString("reset_code_" + userEmail, "");
                long codeTime = prefs.getLong("reset_code_time_" + userEmail, 0);

                // Check if code is expired (15 minutes)
                long currentTime = System.currentTimeMillis();
                long fifteenMinutes = 15 * 60 * 1000;

                if (currentTime - codeTime > fifteenMinutes) {
                    Toast.makeText(this, "Reset code has expired. Please request a new one.", Toast.LENGTH_LONG).show();
                    return;
                }

                if (!resetCode.equals(savedCode)) {
                    Toast.makeText(this, "Invalid reset code", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Save new password
                prefs.edit()
                    .putString("user_password_" + userEmail, newPassword)
                    .remove("reset_code_" + userEmail)
                    .remove("reset_code_time_" + userEmail)
                    .apply();

                Toast.makeText(this, "Password reset successful! Please login with your new password.", Toast.LENGTH_LONG).show();

                // Navigate back to login
                Intent intent = new Intent(this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }
    }
}
