package com.furniturestore.model;

public class KitchenFurniture extends Product {
    private double length;
    private double height;
    private double width;
    private String material;

    public KitchenFurniture() {}

    public KitchenFurniture(String name, double price, String country,
                            double length, double height, double width, String material) {
        super(name, price, country);
        this.length = length;
        this.height = height;
        this.width = width;
        this.material = material;
        setCategory(Category.KITCHEN);
    }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public double getWidth() { return width; }
    public void setWidth(double width) { this.width = width; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
}