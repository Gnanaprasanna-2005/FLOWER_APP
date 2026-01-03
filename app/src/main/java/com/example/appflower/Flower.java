package com.example.appflower;

public class Flower {
    private String name;
    private String price;
    private float rating;
    private int imageResourceId;

    public Flower(String name, String price, float rating, int imageResourceId) {
        this.name = name;
        this.price = price;
        this.rating = rating;
        this.imageResourceId = imageResourceId;
    }

    public String getName() {
        return name;
    }

    public String getPrice() {
        return price;
    }

    public float getRating() {
        return rating;
    }

    public int getImageResourceId() {
        return imageResourceId;
    }
}
