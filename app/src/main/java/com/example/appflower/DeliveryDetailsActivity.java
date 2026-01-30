package com.example.appflower;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import java.util.List;

public class DeliveryDetailsActivity extends AppCompatActivity {
    private RadioGroup addressRadioGroup;
    private String selectedAddressId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery_details);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton addNewAddressBtn = findViewById(R.id.add_new_address_btn);
        AppCompatButton confirmBtn = findViewById(R.id.confirm_btn);
        addressRadioGroup = findViewById(R.id.address_radio_group);

        CardView datePickerCard = findViewById(R.id.date_picker_card);
        TextView tvSelectedDate = findViewById(R.id.tv_selected_date);

        TextView[] timeSlots = {
            findViewById(R.id.time_slot_1),
            findViewById(R.id.time_slot_2),
            findViewById(R.id.time_slot_3),
            findViewById(R.id.time_slot_4)
        };

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        // Load all saved addresses
        loadAddresses();

        if (addNewAddressBtn != null) {
            addNewAddressBtn.setOnClickListener(v -> {
                startActivity(new Intent(this, AddContactActivity.class));
            });
        }

        // Date selection
        if (datePickerCard != null) {
            datePickerCard.setOnClickListener(v -> {
                android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                    String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                    tvSelectedDate.setText(date);
                }, 2024, 4, 28);
                datePickerDialog.show();
            });
        }

        // Time slot selection
        for (TextView slot : timeSlots) {
            if (slot != null) {
                slot.setOnClickListener(v -> {
                    // Reset all slots
                    for (TextView s : timeSlots) {
                        s.setBackgroundResource(R.drawable.search_bar_bg);
                        s.setTextColor(android.graphics.Color.parseColor("#888888"));
                        s.setTypeface(null, android.graphics.Typeface.NORMAL);
                    }
                    // Highlight selected
                    slot.setBackgroundResource(R.drawable.rounded_button_pink);
                    slot.getBackground().setTint(android.graphics.Color.parseColor("#FDF0FF"));
                    slot.setTextColor(android.graphics.Color.parseColor("#E91E63"));
                    slot.setTypeface(null, android.graphics.Typeface.BOLD);
                });
            }
        }

        if (confirmBtn != null) {
            confirmBtn.setOnClickListener(v -> {
                if (selectedAddressId == null) {
                    android.widget.Toast.makeText(this, "Please select an address", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                // Get the selected address
                AddressManager.Address selectedAddress = AddressManager.getAddressById(this, selectedAddressId);
                if (selectedAddress != null) {
                    String fullAddress = selectedAddress.getFullAddressWithContact();
                    String recipient = selectedAddress.getName();

                    android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                    android.content.SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("selected_delivery_address", fullAddress);
                    editor.putString("selected_recipient_name", recipient);
                    editor.apply();

                    saveOrderDetails();
                    CartManager.clearCart();
                    Intent intent = new Intent(this, PaymentDetailsActivity.class);
                    // Pass along any custom bouquet data
                    intent.putExtra("custom_bouquet_id", getIntent().getStringExtra("custom_bouquet_id"));
                    intent.putExtra("total_price", getIntent().getStringExtra("total_price"));
                    intent.putExtra("seller_id", getIntent().getStringExtra("seller_id"));
                    startActivity(intent);
                } else {
                    android.widget.Toast.makeText(this, "Error loading address", android.widget.Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload addresses when returning from Add Contact screen
        loadAddresses();
    }

    /**
     * Load all saved addresses and display them
     */
    private void loadAddresses() {
        if (addressRadioGroup == null) return;

        // Clear existing address cards
        addressRadioGroup.removeAllViews();

        // Get all addresses from AddressManager
        List<AddressManager.Address> addresses = AddressManager.getAllAddresses(this);
        
        // Reverse so newest (last added) are at the top
        java.util.Collections.reverse(addresses);

        if (addresses.isEmpty()) {
            // Show a message if no addresses
            TextView noAddressText = new TextView(this);
            noAddressText.setText("No saved addresses. Add one to continue.");
            noAddressText.setTextColor(android.graphics.Color.parseColor("#888888"));
            noAddressText.setPadding(16, 32, 16, 32);
            addressRadioGroup.addView(noAddressText);
            return;
        }

        // Create a card for each address
        for (AddressManager.Address address : addresses) {
            CardView addressCard = createAddressCard(address);
            addressRadioGroup.addView(addressCard);
        }
    }

    /**
     * Create an address card view
     */
    private CardView createAddressCard(AddressManager.Address address) {
        // Inflate the address card layout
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
        cardView.setContentPadding(12, 12, 12, 12);

        // Create the content layout
        android.widget.RelativeLayout contentLayout = new android.widget.RelativeLayout(this);
        contentLayout.setLayoutParams(new CardView.LayoutParams(
            CardView.LayoutParams.MATCH_PARENT,
            CardView.LayoutParams.WRAP_CONTENT
        ));
        contentLayout.setPadding(12, 12, 12, 12);

        // Icon
        ImageView icon = new ImageView(this);
        icon.setId(View.generateViewId());
        android.widget.RelativeLayout.LayoutParams iconParams = new android.widget.RelativeLayout.LayoutParams(
            (int) (36 * getResources().getDisplayMetrics().density),
            (int) (36 * getResources().getDisplayMetrics().density)
        );
        icon.setLayoutParams(iconParams);
        icon.setBackgroundResource(R.drawable.circle_background);
        icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FDF0FF")));
        icon.setPadding(8, 8, 8, 8);
        
        // Set icon based on label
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
        labelText.setText(getEmojiForLabel(address.getLabel()) + " " + address.getLabel());
        labelText.setTextColor(android.graphics.Color.parseColor("#333333"));
        labelText.setTypeface(null, android.graphics.Typeface.BOLD);
        labelText.setTextSize(14);

        // Address text
        TextView addressText = new TextView(this);
        addressText.setText(address.getName() + " | " + address.getPhone() + "\n" + address.getFullAddress());
        addressText.setTextColor(android.graphics.Color.parseColor("#888888"));
        addressText.setTextSize(12);
        LinearLayout.LayoutParams addressTextParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        addressTextParams.setMargins(0, 8, 0, 0);
        addressText.setLayoutParams(addressTextParams);

        textContainer.addView(labelText);
        textContainer.addView(addressText);

        // Radio button
        RadioButton radioButton = new RadioButton(this);
        radioButton.setId(View.generateViewId());
        android.widget.RelativeLayout.LayoutParams radioParams = new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        radioParams.addRule(android.widget.RelativeLayout.ALIGN_PARENT_END);
        radioParams.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
        radioButton.setLayoutParams(radioParams);

        // Restore selection or set default
        if (selectedAddressId != null) {
            if (selectedAddressId.equals(address.getId())) {
                radioButton.setChecked(true);
            }
        } else if (address.isDefault()) {
            radioButton.setChecked(true);
            selectedAddressId = address.getId();
        }

        // Handle selection
        final String addressId = address.getId();
        View.OnClickListener selectListener = v -> {
            selectedAddressId = addressId;
            radioButton.setChecked(true);
            // Uncheck all other radio buttons
            for (int i = 0; i < addressRadioGroup.getChildCount(); i++) {
                View child = addressRadioGroup.getChildAt(i);
                if (child instanceof CardView && child != cardView) {
                    try {
                        RadioButton rb = (RadioButton) ((android.widget.RelativeLayout) ((CardView) child).getChildAt(0)).getChildAt(2);
                        rb.setChecked(false);
                    } catch (Exception e) {
                        // Skip if structure is different
                    }
                }
            }
        };

        cardView.setOnClickListener(selectListener);
        radioButton.setOnClickListener(selectListener);

        // Add views to content layout
        contentLayout.addView(icon);
        contentLayout.addView(textContainer);
        contentLayout.addView(radioButton);

        cardView.addView(contentLayout);

        return cardView;
    }

    /**
     * Get emoji for address label
     */
    private String getEmojiForLabel(String label) {
        switch (label) {
            case "Home": return "🏠";
            case "Work": return "💼";
            default: return "📍";
        }
    }

    private void saveOrderDetails() {
        List<CartManager.CartItem> cartItems = CartManager.getCartItems();
        
        android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        
        if (cartItems != null && !cartItems.isEmpty()) {
            org.json.JSONArray itemsArray = new org.json.JSONArray();
            for (CartManager.CartItem item : cartItems) {
                try {
                    org.json.JSONObject itemObj = new org.json.JSONObject();
                    itemObj.put("name", item.getName());
                    itemObj.put("price", item.getPrice());
                    itemObj.put("resId", item.getResId());
                    itemObj.put("imageUrl", item.getImageUrl());
                    itemObj.put("quantity", item.getQuantity());
                    itemsArray.put(itemObj);
                } catch (org.json.JSONException e) {
                    e.printStackTrace();
                }
            }
            editor.putString("last_order_items_json", itemsArray.toString());
            editor.putString("last_order_seller_name", "Bloom & Petal");
            editor.putLong("last_order_time", System.currentTimeMillis());
        }
        
        editor.apply();
    }
}
