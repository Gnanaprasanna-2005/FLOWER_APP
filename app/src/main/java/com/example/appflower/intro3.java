package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class intro3 extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro3);

        Button continueButton = findViewById(R.id.continue_button);
        TextView skipBtn = findViewById(R.id.skip_btn);

        if (continueButton != null) {
            continueButton.setOnClickListener(v -> startActivity(new Intent(intro3.this, intro4.class)));
        }

        if (skipBtn != null) {
            skipBtn.setOnClickListener(v -> startActivity(new Intent(intro3.this, RoleSelectionActivity.class)));
        }
    }
}