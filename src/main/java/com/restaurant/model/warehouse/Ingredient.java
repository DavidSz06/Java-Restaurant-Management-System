package com.restaurant.model.warehouse;

import com.restaurant.model.Identifiable;

public class Ingredient implements Identifiable {
    private String id;
    private String name;
    private String unit;
    private double quantity;
    private double minQuantity;

    public Ingredient(String id, String name, String unit, double quantity, double minQuantity) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.quantity = quantity;
        this.minQuantity = minQuantity;
    }

    public boolean isLow() {
        return quantity < minQuantity;
    }

    public void addStock(double amount) {
        this.quantity = this.quantity + amount;
    }

    public void removeStock(double amount) {
        this.quantity = this.quantity - amount;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(double minQuantity) {
        this.minQuantity = minQuantity;
    }
}
