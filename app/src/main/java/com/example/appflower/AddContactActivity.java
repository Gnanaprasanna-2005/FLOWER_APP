package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.RadioButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class AddContactActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);

        ImageView backBtn = findViewById(R.id.back_btn);
        AppCompatButton saveBtn = findViewById(R.id.save_contact_btn);
        RadioGroup labelGroup = findViewById(R.id.label_group);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        if (saveBtn != null) {
            saveBtn.setOnClickListener(v -> {
                android.widget.EditText etName = findViewById(R.id.et_name);
                android.widget.EditText etPhone = findViewById(R.id.et_phone);
                android.widget.EditText etHouse = findViewById(R.id.et_house_number);
                android.widget.EditText etStreet = findViewById(R.id.et_street);
                android.widget.EditText etCity = findViewById(R.id.et_city);
                android.widget.EditText etPincode = findViewById(R.id.et_pincode);

                String name = etName.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String house = etHouse.getText().toString().trim();
                String street = etStreet.getText().toString().trim();
                String city = etCity.getText().toString().trim();
                String pin = etPincode.getText().toString().trim();

                if (name.isEmpty() || phone.isEmpty() || house.isEmpty() || street.isEmpty() || city.isEmpty() || pin.isEmpty()) {
                    android.widget.Toast.makeText(this, "Please fill all fields", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                // Get selected label (Home, Work, Other)
                String label = "Other";
                if (labelGroup != null) {
                    int selectedId = labelGroup.getCheckedRadioButtonId();
                    if (selectedId != -1) {
                        RadioButton selectedRadio = findViewById(selectedId);
                        if (selectedRadio != null) {
                            String rawLabel = selectedRadio.getText().toString();
                            if (rawLabel.contains("Home")) label = "Home";
                            else if (rawLabel.contains("Work")) label = "Work";
                            else label = "Other";
                        }
                    }
                }

                // Create and save address using AddressManager
                AddressManager.Address newAddress = new AddressManager.Address(
                    AddressManager.generateAddressId(),
                    name,
                    phone,
                    house,
                    street,
                    city,
                    pin,
                    label,
                    true // Make new address the default so it appears selected immediately
                );

                AddressManager.saveAddress(this, newAddress);

                // Also save to old SharedPreferences for backward compatibility
                String fullAddress = newAddress.getFullAddressWithContact();
                android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                android.content.SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("new_address_added", true);
                editor.putString("custom_address_val", fullAddress);
                editor.putString("custom_recipient_name", name);
                editor.apply();

                android.widget.Toast.makeText(this, "✅ Address Saved Successfully!", android.widget.Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}
