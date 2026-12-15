package com.restaurant.model.menu;

import java.util.Map;

public class DrinkItem extends MenuItem {
    private boolean alcoholic;
    public DrinkItem(String id, String name, double price, Map<String, Double> recipe, boolean alcoholic) {
        super(id, name, price, recipe);
        this.alcoholic = alcoholic;
    }

    public boolean isAlcoholic() {
        return alcoholic;
    }

    public void setAlcoholic(boolean alcoholic) {
        this.alcoholic = alcoholic;
    }

    @Override
    public double getApplicableTaxRate() {
        return 0.21;
    }

    @Override
    public String getKitchenOrBarNote() {
        return "BAR";
    }
}
