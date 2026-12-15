package com.restaurant.model.menu;
import com.restaurant.model.Identifiable;
import java.util.Map;

public abstract class MenuItem implements Identifiable, Comparable<MenuItem> {
    private String id;
    private String name;
    private double price;
    private boolean available;
    private Map<String, Double> recipe;

    public MenuItem(String id, String name, double price, Map<String, Double> recipe) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.recipe = recipe;
        this.available = true;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public int compareTo(MenuItem other) {
        return name.compareTo(other.name);
    }

    public abstract double getApplicableTaxRate();
    public abstract String getKitchenOrBarNote();

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, Double> getRecipe() {
        return recipe;
    }

    public void setRecipe(Map<String, Double> recipe) {
        this.recipe = recipe;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
