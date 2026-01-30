package com.example.appflower;

public class Flower {
    private String id;
    private String name;
    private String price;
    private float rating;
    private String imageUrl;
    private int resId = 0;
    private String description;
    private String sellerId;

    public Flower(String id, String name, String price, float rating, String imageUrl, String description, String sellerId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.description = description;
        this.sellerId = sellerId;
    }

    public Flower(String name, String price, float rating, int resId, String description) {
        this.id = "0";
        this.name = name;
        this.price = price;
        this.rating = rating;
        this.resId = resId;
        this.description = description;
        this.sellerId = "1"; // Default mockup seller
    }

    public String getId() { return id; }
    public String getSellerId() { return sellerId; }
    public String getName() { return name; }
    public String getPrice() { return price; }
    public float getRating() { return rating; }
    public String getImageUrl() { return imageUrl; }
    public int getResId() { return resId; }
    public String getDescription() { return description; }
}
