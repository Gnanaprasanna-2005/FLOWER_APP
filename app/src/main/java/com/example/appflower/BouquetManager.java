package com.example.appflower;

import java.util.ArrayList;
import java.util.List;

public class BouquetManager {
    public static class SellerBouquet {
        private String name;
        private String price;
        private String description;
        private String category;
        private String imageUri; // URI as string for local gallery images
        private int resId = 0;

        public SellerBouquet(String name, String price, String description, String category, String imageUri) {
            this.name = name;
            this.price = price;
            this.description = description;
            this.category = category;
            this.imageUri = imageUri;
        }

        public SellerBouquet(String name, String price, String description, String category, int resId) {
            this.name = name;
            this.price = price;
            this.description = description;
            this.category = category;
            this.resId = resId;
        }

        public String getName() { return name; }
        public String getPrice() { return price; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
        public String getImageUri() { return imageUri; }
        public int getResId() { return resId; }
    }

    private static List<SellerBouquet> bouquets = new ArrayList<>();

    static {
        // Mock data for initial display with respective images
        bouquets.add(new SellerBouquet("Rose Elegance", "₹1299", "12 stems of premium red roses", "Roses", R.drawable.red_rose));
        bouquets.add(new SellerBouquet("Tulip Delight", "₹999", "10 stems of fresh tulips", "Seasonal", R.drawable.rose));
        bouquets.add(new SellerBouquet("Lily Serenity", "₹1499", "15 stems of elegant lilies", "Wedding", R.drawable.flower));
    }

    public static void addBouquet(SellerBouquet bouquet) {
        bouquets.add(0, bouquet); // Add to top
    }

    public static List<SellerBouquet> getBouquets() {
        return bouquets;
    }
}
