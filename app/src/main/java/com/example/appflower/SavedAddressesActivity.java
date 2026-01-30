package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import java.util.List;

public class SavedAddressesActivity extends AppCompatActivity {
    private LinearLayout addressContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_addresses);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton addAddressBtn = findViewById(R.id.add_address_btn);
        addressContainer = findViewById(R.id.address_container);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (addAddressBtn != null) {
            addAddressBtn.setOnClickListener(v -> {
                startActivity(new Intent(SavedAddressesActivity.this, AddContactActivity.class));
            });
        }

        loadAddresses();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAddresses();
    }

    private void loadAddresses() {
        if (addressContainer == null) return;

        addressContainer.removeAllViews();
        List<AddressManager.Address> addresses = AddressManager.getAllAddresses(this);
        
        // Reverse so newest (last added) are at the top
        java.util.Collections.reverse(addresses);

        if (addresses.isEmpty()) {
            TextView noAddressText = new TextView(this);
            noAddressText.setText("No saved addresses. Add one to get started!");
            noAddressText.setTextColor(android.graphics.Color.parseColor("#888888"));
            noAddressText.setPadding(32, 64, 32, 64);
            noAddressText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            addressContainer.addView(noAddressText);
            return;
        }

        for (AddressManager.Address address : addresses) {
            addressContainer.addView(createAddressCard(address));
        }
    }

    private View createAddressCard(AddressManager.Address address) {
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 32);
        cardView.setLayoutParams(cardParams);
        cardView.setRadius(16 * getResources().getDisplayMetrics().density);
        cardView.setCardElevation(0);
        cardView.setCardBackgroundColor(android.graphics.Color.WHITE);

        android.widget.RelativeLayout contentLayout = new android.widget.RelativeLayout(this);
        contentLayout.setLayoutParams(new CardView.LayoutParams(
            CardView.LayoutParams.MATCH_PARENT,
            CardView.LayoutParams.WRAP_CONTENT
        ));
        contentLayout.setPadding(32, 32, 32, 32);

        // Icon
        ImageView icon = new ImageView(this);
        icon.setId(View.generateViewId());
        float density = getResources().getDisplayMetrics().density;
        android.widget.RelativeLayout.LayoutParams iconParams = new android.widget.RelativeLayout.LayoutParams(
            (int) (36 * density),
            (int) (36 * density)
        );
        icon.setLayoutParams(iconParams);
        icon.setBackgroundResource(R.drawable.circle_background);
        icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FDF0FF")));
        icon.setPadding(8, 8, 8, 8);
        
        if (address.getLabel().equals("Home")) {
            icon.setImageResource(android.R.drawable.ic_menu_myplaces);
        } else if (address.getLabel().equals("Work")) {
            icon.setImageResource(android.R.drawable.ic_menu_agenda);
        } else {
            icon.setImageResource(android.R.drawable.ic_menu_directions);
        }
        icon.setImageTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#7E57C2")));

        // Text container
        LinearLayout textContainer = new LinearLayout(this);
        textContainer.setId(View.generateViewId());
        android.widget.RelativeLayout.LayoutParams textParams = new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        textParams.addRule(android.widget.RelativeLayout.END_OF, icon.getId());
        textParams.setMargins(48, 0, 0, 0);
        textContainer.setLayoutParams(textParams);
        textContainer.setOrientation(LinearLayout.VERTICAL);

        // Label text
        TextView labelText = new TextView(this);
        String label = address.getLabel();
        String emoji = label.equals("Home") ? "🏠" : (label.equals("Work") ? "💼" : "📍");
        labelText.setText(emoji + " " + label + (address.isDefault() ? " (Default)" : ""));
        labelText.setTextColor(android.graphics.Color.parseColor("#333333"));
        labelText.setTypeface(null, android.graphics.Typeface.BOLD);
        labelText.setTextSize(16);

        // Address text
        TextView addressText = new TextView(this);
        addressText.setText(address.getName() + " | " + address.getPhone() + "\n" + address.getFullAddress());
        addressText.setTextColor(android.graphics.Color.parseColor("#666666"));
        addressText.setTextSize(14);
        LinearLayout.LayoutParams addressTextParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        addressTextParams.setMargins(0, 8, 0, 0);
        addressText.setLayoutParams(addressTextParams);

        textContainer.addView(labelText);
        textContainer.addView(addressText);

        // Delete icon
        ImageView deleteBtn = new ImageView(this);
        android.widget.RelativeLayout.LayoutParams deleteParams = new android.widget.RelativeLayout.LayoutParams(
            (int) (24 * density),
            (int) (24 * density)
        );
        deleteParams.addRule(android.widget.RelativeLayout.ALIGN_PARENT_END);
        deleteParams.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
        deleteBtn.setLayoutParams(deleteParams);
        deleteBtn.setImageResource(android.R.drawable.ic_menu_delete);
        deleteBtn.setImageTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E91E63")));
        deleteBtn.setAlpha(0.6f);
        
        deleteBtn.setOnClickListener(v -> {
            AddressManager.deleteAddress(this, address.getId());
            Toast.makeText(this, "Address deleted", Toast.LENGTH_SHORT).show();
            loadAddresses();
        });

        contentLayout.addView(icon);
        contentLayout.addView(textContainer);
        contentLayout.addView(deleteBtn);

        cardView.addView(contentLayout);
        
        // Long click to set as default
        cardView.setOnLongClickListener(v -> {
            AddressManager.setDefaultAddress(this, address.getId());
            Toast.makeText(this, "Set as default address", Toast.LENGTH_SHORT).show();
            loadAddresses();
            return true;
        });

        return cardView;
    }
}