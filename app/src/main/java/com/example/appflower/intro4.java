package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class intro4 extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro4);

        Button continueButton = findViewById(R.id.continue_button);
        if (continueButton != null) {
            continueButton.setOnClickListener(v -> startActivity(new Intent(intro4.this, RoleSelectionActivity.class)));
        }
    }
}