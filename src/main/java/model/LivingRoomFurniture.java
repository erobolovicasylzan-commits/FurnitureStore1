package com.furniturestore.model;

public class LivingRoomFurniture extends Product {
    private String furnitureType;
    private String manufacturer;

    public LivingRoomFurniture() {}

    public LivingRoomFurniture(String name, double price, String country,
                               String furnitureType, String manufacturer) {
        super(name, price, country);
        this.furnitureType = furnitureType;
        this.manufacturer = manufacturer;
        setCategory(Category.LIVING_ROOM);
    }

    public String getFurnitureType() { return furnitureType; }
    public void setFurnitureType(String type) { this.furnitureType = type; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
}