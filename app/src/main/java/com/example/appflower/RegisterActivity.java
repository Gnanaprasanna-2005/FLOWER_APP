package com.example.appflower;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private EditText usernameInput, emailInput, phoneInput, addressInput, dobInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        usernameInput = findViewById(R.id.usernameEt);
        emailInput = findViewById(R.id.emailEt);
        phoneInput = findViewById(R.id.phoneEt);
        addressInput = findViewById(R.id.addressEt);
        dobInput = findViewById(R.id.dobEt);
        passwordInput = findViewById(R.id.passwordEt);
        
        Button createAccountBtn = findViewById(R.id.createAccountBtn);
        TextView alreadyRegistered = findViewById(R.id.alreadyRegistered);
        TextView privacyPolicyLink = findViewById(R.id.privacyPolicyLink);

        String roleFromIntent = getIntent().getStringExtra("ROLE");
        final String role = (roleFromIntent != null) ? roleFromIntent : "Buyer";

        // Date of Birth Picker with Restriction (Must be at least 13 years old)
        if (dobInput != null) {
            dobInput.setOnClickListener(v -> {
                final Calendar c = Calendar.getInstance();
                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                        (view, year1, monthOfYear, dayOfMonth) -> dobInput.setText(year1 + "-" + (monthOfYear + 1) + "-" + dayOfMonth),
                        year, month, day);
                
                // Restrict to max 13 years ago from today
                Calendar maxDate = Calendar.getInstance();
                maxDate.add(Calendar.YEAR, -13);
                datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
                datePickerDialog.show();
            });
        }

        createAccountBtn.setOnClickListener(v -> {
            if (validateFields()) {
                performRegistration(role);
            }
        });

        alreadyRegistered.setOnClickListener(v -> finish());
        
        if (privacyPolicyLink != null) {
            privacyPolicyLink.setOnClickListener(v -> {
                startActivity(new Intent(this, TermsOfServiceActivity.class));
            });
        }
    }

    private boolean validateFields() {
        String name = usernameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        String dob = dobInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // 1. Name: Letters only
        if (!Pattern.matches("^[a-zA-Z\\s]+$", name)) {
            usernameInput.setError("Name must contain letters only");
            return false;
        }

        // 2. Email format
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Invalid email format");
            return false;
        }

        // 3. Mobile: Exactly 10 digits
        if (phone.length() != 10 || !TextUtils.isDigitsOnly(phone)) {
            phoneInput.setError("Mobile number must be exactly 10 digits");
            return false;
        }

        // 4. Address: Mandatory
        if (TextUtils.isEmpty(address)) {
            addressInput.setError("Address is mandatory");
            return false;
        }

        // 5. DOB: Mandatory
        if (TextUtils.isEmpty(dob)) {
            dobInput.setError("Date of Birth is required");
            return false;
        }

        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            return false;
        }

        return true;
    }

    private void performRegistration(String role) {
        // API Register Logic here...
        Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
        finish();
    }
}