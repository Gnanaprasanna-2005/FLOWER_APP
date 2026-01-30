package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        ImageView backBtn = findViewById(R.id.back_btn);
        TextView doneBtn = findViewById(R.id.done_btn);
        AppCompatButton logoutBtn = findViewById(R.id.logout_btn);

        // Individual rows for navigation
        View profileRow = findViewById(R.id.item_profile);
        View passwordRow = findViewById(R.id.item_password);
        View addressesRow = findViewById(R.id.item_addresses);
        View helpRow = findViewById(R.id.item_help);
        View contactRow = findViewById(R.id.item_contact);
        View privacyRow = findViewById(R.id.item_privacy);
        View termsRow = findViewById(R.id.item_terms);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (doneBtn != null) {
            doneBtn.setOnClickListener(v -> finish());
        }

        // Navigation to ProfileActivity
        if (profileRow != null) {
            profileRow.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        }
        
        // Navigation to ChangePasswordActivity
        if (passwordRow != null) {
            passwordRow.setOnClickListener(v -> startActivity(new Intent(this, ChangePasswordActivity.class)));
        }

        // Navigation to SavedAddressesActivity
        if (addressesRow != null) {
            addressesRow.setOnClickListener(v -> startActivity(new Intent(this, SavedAddressesActivity.class)));
        }

        // Navigation to TrackOrderActivity
        View trackOrderRow = findViewById(R.id.item_track_order);
        if (trackOrderRow != null) {
            trackOrderRow.setOnClickListener(v -> startActivity(new Intent(this, TrackOrderActivity.class)));
        }

        // Navigation to VerifyAccountActivity
        View verifyAccountRow = findViewById(R.id.item_verify_account);
        if (verifyAccountRow != null) {
            verifyAccountRow.setOnClickListener(v -> startActivity(new Intent(this, VerifyAccountActivity.class)));
        }

        // Navigation to DeleteAccountActivity
        View deleteAccountRow = findViewById(R.id.item_delete_account);
        if (deleteAccountRow != null) {
            deleteAccountRow.setOnClickListener(v -> startActivity(new Intent(this, DeleteAccountActivity.class)));
        }

        // Navigation to HelpCenterActivity
        if (helpRow != null) {
            helpRow.setOnClickListener(v -> startActivity(new Intent(this, HelpCenterActivity.class)));
        }

        // Navigation to ContactUsActivity
        if (contactRow != null) {
            contactRow.setOnClickListener(v -> startActivity(new Intent(this, ContactUsActivity.class)));
        }

        // Navigation to Privacy Policy (using Terms of Service Activity)
        if (privacyRow != null) {
            privacyRow.setOnClickListener(v -> {
                Intent intent = new Intent(this, TermsOfServiceActivity.class);
                intent.putExtra("TYPE", "PRIVACY_POLICY");
                startActivity(intent);
            });
        }

        // Navigation to TermsOfServiceActivity
        if (termsRow != null) {
            termsRow.setOnClickListener(v -> {
                Intent intent = new Intent(this, TermsOfServiceActivity.class);
                intent.putExtra("TYPE", "TERMS_OF_SERVICE");
                startActivity(intent);
            });
        }

        if (logoutBtn != null) {
            logoutBtn.setOnClickListener(v -> {
                Intent intent = new Intent(SettingsActivity.this, RoleSelectionActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }
    }
}