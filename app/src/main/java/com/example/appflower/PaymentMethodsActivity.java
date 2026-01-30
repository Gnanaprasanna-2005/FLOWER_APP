package com.example.appflower;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class PaymentMethodsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_methods);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton addPaymentBtn = findViewById(R.id.add_payment_btn);
        
        View cardPhonePe = findViewById(R.id.card_phonepe);
        View cardCOD = findViewById(R.id.card_cod);
        
        RadioButton radioPhonePe = findViewById(R.id.radio_phonepe);
        RadioButton radioCOD = findViewById(R.id.radio_cod);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (cardPhonePe != null) {
            cardPhonePe.setOnClickListener(v -> {
                if (radioPhonePe != null) radioPhonePe.setChecked(true);
                if (radioCOD != null) radioCOD.setChecked(false);
                
                // UPI Deep Link for PhonePe
                String upiUri = "upi://pay?pa=merchant@upi&pn=FlowerApp&mc=0000&tid=1234&tr=5678&tn=Flower%20Purchase&am=1.00&cu=INR";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(upiUri));
                
                // Specifically targeting PhonePe if possible
                intent.setPackage("com.phonepe.app");
                
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    // If PhonePe is not installed, try general UPI chooser
                    intent.setPackage(null);
                    try {
                        startActivity(Intent.createChooser(intent, "Pay with..."));
                    } catch (Exception ex) {
                        Toast.makeText(this, "No UPI app found", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        if (cardCOD != null) {
            cardCOD.setOnClickListener(v -> {
                if (radioPhonePe != null) radioPhonePe.setChecked(false);
                if (radioCOD != null) radioCOD.setChecked(true);
                
                Toast.makeText(this, "Selected Cash on Delivery", Toast.LENGTH_SHORT).show();
                
                // Navigate to Confirmation
                startActivity(new Intent(this, ConfirmationActivity.class));
                finish();
            });
        }

        if (addPaymentBtn != null) {
            addPaymentBtn.setOnClickListener(v -> {
                Toast.makeText(this, "Feature coming soon!", Toast.LENGTH_SHORT).show();
            });
        }
    }
}