package com.example.appflower;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.tabs.TabLayout;

public class SearchActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        ImageView backBtn = findViewById(R.id.back_btn);
        TabLayout tabLayout = findViewById(R.id.search_tab_layout);
        EditText searchEditText = findViewById(R.id.search_edit_text);
        TextView clearAllBtn = findViewById(R.id.clear_all_btn);
        LinearLayout recentItemsContainer = findViewById(R.id.recent_items_container);

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }

        // Logic for Clear All button
        if (clearAllBtn != null && recentItemsContainer != null) {
            clearAllBtn.setOnClickListener(v -> {
                // Remove all recent search items from the view
                recentItemsContainer.setVisibility(View.GONE);
            });
        }

        // Logic for sliding bar (TabLayout)
        if (tabLayout != null) {
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    // Handle filtering logic for Boutiques or Bouquets
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {}

                @Override
                public void onTabReselected(TabLayout.Tab tab) {}
            });
        }

        // Auto-switch tabs based on search text
        if (searchEditText != null && tabLayout != null) {
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String query = s.toString().toLowerCase();
                    // Using null checks to avoid potential NullPointerExceptions
                    if (query.contains("bouq") && tabLayout.getTabCount() > 1) {
                        TabLayout.Tab tab = tabLayout.getTabAt(1);
                        if (tab != null) {
                            tab.select();
                        }
                    } else if (query.contains("bout") && tabLayout.getTabCount() > 0) {
                        TabLayout.Tab tab = tabLayout.getTabAt(0);
                        if (tab != null) {
                            tab.select();
                        }
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }
}