package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class ContactUsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton sendMsgBtn = findViewById(R.id.send_msg_btn);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (sendMsgBtn != null) {
            sendMsgBtn.setOnClickListener(v -> {
                // Logic to send message would go here
                finish();
            });
        }
    }
}