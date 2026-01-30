package com.example.appflower;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class CustomizeBouquetActivity extends AppCompatActivity {

    private String selectedOccasion = "";
    private String selectedPrice = "₹1000";
    private String selectedFlowers = "";
    private String selectedColor = "";
    private EditText etPrompt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customize_bouquet);

        ImageView backBtn = findViewById(R.id.back_btn);
        SeekBar budgetSeekBar = findViewById(R.id.budget_seekbar);
        TextView budgetValue = findViewById(R.id.budget_value);
        AppCompatButton generateBtn = findViewById(R.id.generate_btn);
        etPrompt = findViewById(R.id.et_prompt);

        View occBirthday = findViewById(R.id.occ_birthday);
        View occWedding = findViewById(R.id.occ_wedding);
        View occAnniversary = findViewById(R.id.occ_anniversary);
        ChipGroup chipGroup = findViewById(R.id.pref_chip_group);

        View colorPink = findViewById(R.id.color_pink);
        View colorYellow = findViewById(R.id.color_yellow);
        View colorGreen = findViewById(R.id.color_green);
        View colorBlue = findViewById(R.id.color_blue);
        View colorOrange = findViewById(R.id.color_orange);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        View.OnClickListener occasionListener = v -> {
            occBirthday.setBackgroundColor(Color.TRANSPARENT);
            occWedding.setBackgroundColor(Color.TRANSPARENT);
            occAnniversary.setBackgroundColor(Color.TRANSPARENT);
            v.setBackgroundColor(Color.parseColor("#FCE4EC"));
            
            if (v.getId() == R.id.occ_birthday) selectedOccasion = "Birthday";
            else if (v.getId() == R.id.occ_wedding) selectedOccasion = "Wedding";
            else if (v.getId() == R.id.occ_anniversary) selectedOccasion = "Anniversary";
            updatePrompt();
        };

        if (occBirthday != null) occBirthday.setOnClickListener(occasionListener);
        if (occWedding != null) occWedding.setOnClickListener(occasionListener);
        if (occAnniversary != null) occAnniversary.setOnClickListener(occasionListener);

        if (budgetSeekBar != null) {
            budgetSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    selectedPrice = "₹" + progress;
                    budgetValue.setText(selectedPrice);
                    updatePrompt();
                }
                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        if (chipGroup != null) {
            chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                StringBuilder flowers = new StringBuilder();
                for (int id : checkedIds) {
                    Chip chip = findViewById(id);
                    if (chip != null) flowers.append(chip.getText().toString()).append(", ");
                }
                selectedFlowers = flowers.toString();
                updatePrompt();
            });
        }

        View.OnClickListener colorListener = v -> {
            if (v.getId() == R.id.color_pink) selectedColor = "Pink";
            else if (v.getId() == R.id.color_yellow) selectedColor = "Yellow";
            else if (v.getId() == R.id.color_green) selectedColor = "Green";
            else if (v.getId() == R.id.color_blue) selectedColor = "Blue";
            else if (v.getId() == R.id.color_orange) selectedColor = "Orange";
            updatePrompt();
        };

        if (colorPink != null) colorPink.setOnClickListener(colorListener);
        if (colorYellow != null) colorYellow.setOnClickListener(colorListener);
        if (colorGreen != null) colorGreen.setOnClickListener(colorListener);
        if (colorBlue != null) colorBlue.setOnClickListener(colorListener);
        if (colorOrange != null) colorOrange.setOnClickListener(colorListener);

        if (generateBtn != null) {
            generateBtn.setOnClickListener(v -> {
                Intent intent = new Intent(CustomizeBouquetActivity.this, AIProcessingActivity.class);
                intent.putExtra("occasion", selectedOccasion.isEmpty() ? "Special Occasion" : selectedOccasion);
                intent.putExtra("flowers", selectedFlowers.isEmpty() ? "Mixed Flowers" : selectedFlowers);
                intent.putExtra("color", selectedColor.isEmpty() ? "Multicolor" : selectedColor);
                startActivity(intent);
            });
        }
    }

    private void updatePrompt() {
        String prompt = "Create a bouquet for a " + selectedOccasion + 
                       " with a budget of " + selectedPrice;
        if (!selectedFlowers.isEmpty()) prompt += ", including " + selectedFlowers;
        if (!selectedColor.isEmpty()) prompt += " with a " + selectedColor + " theme.";
        if (etPrompt != null) etPrompt.setText(prompt);
    }
}