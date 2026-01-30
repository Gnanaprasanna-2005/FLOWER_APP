package com.example.appflower;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    public static class CartItem {
        private String name;
        private String price;
        private int resId;
        private String imageUrl;
        private int quantity;
        private String sellerId;
        private String bouquetId;

        public CartItem(String name, String price, int resId, String imageUrl, int quantity, String sellerId, String bouquetId) {
            this.name = name;
            this.price = price;
            this.resId = resId;
            this.imageUrl = imageUrl;
            this.quantity = quantity;
            this.sellerId = sellerId != null ? sellerId : "1";
            this.bouquetId = bouquetId != null ? bouquetId : "0";
        }

        public String getName() { return name; }
        public String getPrice() { return price; }
        public int getResId() { return resId; }
        public String getImageUrl() { return imageUrl; }
        public int getQuantity() { return quantity; }
        public String getSellerId() { return sellerId; }
        public String getBouquetId() { return bouquetId; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }

    private static List<CartItem> cartItems = new ArrayList<>();

    public static void addItem(String name, String price, int resId, String imageUrl, int quantity, String sellerId, String bouquetId) {
        // Check if item already exists
        for (CartItem item : cartItems) {
            if (item.getName().equals(name)) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        cartItems.add(new CartItem(name, price, resId, imageUrl, quantity, sellerId, bouquetId));
    }

    public static List<CartItem> getCartItems() {
        return cartItems;
    }

    public static void clearCart() {
        cartItems.clear();
    }
    
    public static double getTotalPrice() {
        double total = 0;
        for (CartItem item : cartItems) {
            try {
                // Strip symbol and parse
                String cleanPrice = item.getPrice().replaceAll("[^\\d.]", "");
                total += Double.parseDouble(cleanPrice) * item.getQuantity();
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }
        return total;
    }
}
