package com.restaurant.model.menu;

import java.util.Map;

public class FoodItem extends MenuItem {
    private boolean vegetarian;
    public FoodItem(String id, String name, double price, Map<String, Double> recipe, boolean vegetarian) {
        super(id, name, price, recipe);
        this.vegetarian = vegetarian;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    @Override
    public double getApplicableTaxRate() {
        return 0.11;
    }

    @Override
    public String getKitchenOrBarNote() {
        return "KITCHEN";
    }
}
