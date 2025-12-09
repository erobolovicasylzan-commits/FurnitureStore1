package com.furniturestore.model;

public class Product {
    private int id;
    private String name;
    private double price;
    private String manufacturerCountry;
    private Category category;

    public enum Category {
        LIVING_ROOM, KITCHEN, BATHROOM
    }

    public Product() {}

    public Product(String name, double price, String manufacturerCountry) {
        this.name = name;
        this.price = price;
        this.manufacturerCountry = manufacturerCountry;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getManufacturerCountry() { return manufacturerCountry; }
    public void setManufacturerCountry(String country) { this.manufacturerCountry = country; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}