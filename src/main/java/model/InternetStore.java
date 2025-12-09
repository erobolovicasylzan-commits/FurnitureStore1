package com.furniturestore.model;

import java.util.Date;

public class InternetStore {
    private String storeName;
    private String productName;
    private String manufacturerCountry;
    private String paymentMethod;
    private double purchaseAmount;
    private Date saleDate;
    private String customerFullName;

    public InternetStore() {}

    public InternetStore(String storeName, String productName, String manufacturerCountry,
                         String paymentMethod, double purchaseAmount, Date saleDate,
                         String customerFullName) {
        this.storeName = storeName;
        this.productName = productName;
        this.manufacturerCountry = manufacturerCountry;
        this.paymentMethod = paymentMethod;
        this.purchaseAmount = purchaseAmount;
        this.saleDate = saleDate;
        this.customerFullName = customerFullName;
    }

    // Геттеры и сеттеры
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getManufacturerCountry() { return manufacturerCountry; }
    public void setManufacturerCountry(String country) { this.manufacturerCountry = country; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public double getPurchaseAmount() { return purchaseAmount; }
    public void setPurchaseAmount(double amount) { this.purchaseAmount = amount; }

    public Date getSaleDate() { return saleDate; }
    public void setSaleDate(Date saleDate) { this.saleDate = saleDate; }

    public String getCustomerFullName() { return customerFullName; }
    public void setCustomerFullName(String name) { this.customerFullName = name; }
}