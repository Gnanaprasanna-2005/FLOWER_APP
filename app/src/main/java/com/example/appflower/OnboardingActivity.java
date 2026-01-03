package com.example.appflower;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        Button continueBtn = findViewById(R.id.continueBtn);
        continueBtn.setOnClickListener(v -> {
            // Handle continue logic or navigate to next screen
        });
    }
}