package com.restaurant.model.order;

public class OrderItem {
    private String menuItemId;
    private String name;
    private double unitPrice;
    private double taxRate;
    private int quantity;
    private String notes;

    public OrderItem(String menuItemId, String name, double unitPrice, double taxRate, int quantity, String notes) {
        this.menuItemId = menuItemId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.taxRate = taxRate;
        this.quantity = quantity;
        this.notes = notes;
    }

    public double getLineTotal() {
        return unitPrice * quantity;
    }

    public String getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(String menuItemId) {
        this.menuItemId = menuItemId;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(double taxRate) {
        this.taxRate = taxRate;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
