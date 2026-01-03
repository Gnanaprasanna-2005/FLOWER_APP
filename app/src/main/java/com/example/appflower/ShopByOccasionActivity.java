package com.example.appflower;

import android.os.Bundle;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ShopByOccasionActivity extends AppCompatActivity {

    private RecyclerView rvFlowers;
    private FlowersAdapter flowersAdapter;
    private List<Flower> flowerList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_by_occasion);

        // Initialize Views
        rvFlowers = findViewById(R.id.rv_occasional_flowers);
        ImageButton btnBack = findViewById(R.id.btn_back);

        // Set up Back Button
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Initialize Data
        flowerList = new ArrayList<>();
        // Note: Using ic_launcher as placeholder. Replace with actual drawable resources.
        flowerList.add(new Flower("Paradise On Earth Carnations Flower Bouquet", "₹1500", 4.0f, R.mipmap.ic_launcher));
        flowerList.add(new Flower("Mixed Brilliance Gerbera Flower Bouquet", "₹749", 3.9f, R.mipmap.ic_launcher));
        flowerList.add(new Flower("Peachy Pink Bouquet", "₹1329", 4.2f, R.mipmap.ic_launcher));
        
        // Adding a few more for scrolling effect similar to previous screen
        flowerList.add(new Flower("Sunny Day Lilies", "₹1100", 4.6f, R.mipmap.ic_launcher));
        flowerList.add(new Flower("Lavender Dreams", "₹1600", 4.3f, R.mipmap.ic_launcher));

        // Set up RecyclerView
        rvFlowers.setLayoutManager(new LinearLayoutManager(this));
        flowersAdapter = new FlowersAdapter(flowerList);
        rvFlowers.setAdapter(flowersAdapter);
    }
}