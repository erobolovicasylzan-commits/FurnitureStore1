package com.furniturestore.model;

public class BathroomFurniture extends Product {
    private boolean waterResistant;

    public BathroomFurniture() {}

    public BathroomFurniture(String name, double price, String country, boolean waterResistant) {
        super(name, price, country);
        this.waterResistant = waterResistant;
        setCategory(Category.BATHROOM);
    }

    public boolean isWaterResistant() { return waterResistant; }
    public void setWaterResistant(boolean waterResistant) { this.waterResistant = waterResistant; }
}