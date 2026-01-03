package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class intro extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        Button continueButton = findViewById(R.id.continue_button);
        TextView skipBtn = findViewById(R.id.skip_btn);

        continueButton.setOnClickListener(v -> {
            // Intent to next screen
            Intent intent = new Intent(intro.this, intro2.class);
            startActivity(intent);
        });

        skipBtn.setOnClickListener(v -> {
            // Skip logic to skip all intros
            Intent intent = new Intent(intro.this, RoleSelectionActivity.class);
            startActivity(intent);
        });
    }
}