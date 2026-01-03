package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class LogoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.logofile);

        Button startOrder = findViewById(R.id.startOrderBtn);
        startOrder.setOnClickListener(v -> {
            Intent intent = new Intent(LogoActivity.this, intro.class);
            startActivity(intent);
        });
    }
}