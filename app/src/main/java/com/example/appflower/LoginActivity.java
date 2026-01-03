package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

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

        loginBtn.setOnClickListener(v -> {
            if (role.equalsIgnoreCase("Seller")) {
                Log.d("LOGIN_DEBUG", "Navigating to Seller Dashboard");
                startActivity(new Intent(LoginActivity.this, SellerDashboardActivity.class));
            } else {
                Log.d("LOGIN_DEBUG", "Navigating to Buyer Main Page");
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
            }
        });

        signUpText.setOnClickListener(v -> {
            if (role.equalsIgnoreCase("Seller")) {
                startActivity(new Intent(LoginActivity.this, SellerRegisterActivity.class));
            } else {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                intent.putExtra("ROLE", role);
                startActivity(intent);
            }
        });
    }
}