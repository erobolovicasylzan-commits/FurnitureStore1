package com.furniturestore.model;

import java.util.ArrayList;
import java.util.List;

public class ProductList {
    private List<Product> products;

    public ProductList() {
        this.products = new ArrayList<>();
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void printProductList() {
        System.out.println("\n=== СПИСОК ТОВАРОВ ===");
        for (Product product : products) {
            System.out.println(product.getName() + " - " + product.getPrice() + " руб.");
        }
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }
}