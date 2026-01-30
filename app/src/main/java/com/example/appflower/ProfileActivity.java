package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }

    private void updateUI() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        
        android.widget.TextView tvName = findViewById(R.id.profile_name);
        android.widget.TextView tvEmail = findViewById(R.id.profile_email);
        android.widget.TextView tvPhone = findViewById(R.id.profile_phone);
        
        if (tvName != null) tvName.setText(prefs.getString("username", "User"));
        if (tvEmail != null) tvEmail.setText(prefs.getString("email", "amelia.clarke@email.com"));
        if (tvPhone != null) tvPhone.setText(prefs.getString("phone", "(123) 456-7890"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ImageView backBtn = findViewById(R.id.back_btn);
        
        // Rows for navigation
        View nameRow = findViewById(R.id.row_full_name);
        View emailRow = findViewById(R.id.row_email);
        View phoneRow = findViewById(R.id.row_phone);
        View passwordRow = findViewById(R.id.row_password);
        View logoutRow = findViewById(R.id.row_logout);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        // Navigation to Edit Email
        if (nameRow != null) {
            nameRow.setOnClickListener(v -> startActivity(new Intent(this, EditNameActivity.class)));
        }

        if (emailRow != null) {
            emailRow.setOnClickListener(v -> startActivity(new Intent(this, EditEmailActivity.class)));
        }

        // Navigation to Edit Phone
        if (phoneRow != null) {
            phoneRow.setOnClickListener(v -> startActivity(new Intent(this, EditPhoneActivity.class)));
        }

        // Navigation to Change Password
        if (passwordRow != null) {
            passwordRow.setOnClickListener(v -> startActivity(new Intent(this, ChangePasswordActivity.class)));
        }

        // Logout Logic
        if (logoutRow != null) {
            logoutRow.setOnClickListener(v -> {
                // Clear session
                android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                prefs.edit().clear().apply();

                Intent intent = new Intent(this, RoleSelectionActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }
}