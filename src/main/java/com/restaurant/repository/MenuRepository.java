package com.restaurant.repository;

import com.restaurant.model.menu.DrinkItem;
import com.restaurant.model.menu.FoodItem;
import com.restaurant.model.menu.MenuItem;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * menu.txt: FOOD|DRINK;id;name;price;available;recipe;vegetarianOrAlcoholic
 * recipe: "I1=0.3,I2=0.05" (ingredient id = quantity per portion), empty when there is none.
 */
public class MenuRepository extends TextFileRepository<MenuItem> {

    public MenuRepository(Path file) {
        super(file);
    }

    @Override
    protected String toLine(MenuItem m) {
        String kind;
        boolean flag;
        if (m instanceof FoodItem) {
            kind = "FOOD";
            flag = ((FoodItem) m).isVegetarian();
        } else {
            kind = "DRINK";
            flag = ((DrinkItem) m).isAlcoholic();
        }
        return kind + ";" + m.getId() + ";" + m.getName() + ";" + m.getPrice() + ";" + m.isAvailable() + ";"
                + recipeToText(m.getRecipe()) + ";" + flag;
    }

    @Override
    protected MenuItem fromLine(String[] f) {
        Map<String, Double> recipe = textToRecipe(f[5]);
        boolean flag = Boolean.parseBoolean(f[6]);
        MenuItem item;
        if (f[0].equals("FOOD")) {
            item = new FoodItem(f[1], f[2], Double.parseDouble(f[3]), recipe, flag);
        } else if (f[0].equals("DRINK")) {
            item = new DrinkItem(f[1], f[2], Double.parseDouble(f[3]), recipe, flag);
        } else {
            throw new IllegalArgumentException("Unknown menu item kind: " + f[0]);
        }
        item.setAvailable(Boolean.parseBoolean(f[4]));
        return item;
    }

    private static String recipeToText(Map<String, Double> recipe) {
        String text = "";
        for (String ingredientId : recipe.keySet()) {
            if (!text.isEmpty()) {
                text += ",";
            }
            text += ingredientId + "=" + recipe.get(ingredientId);
        }
        return text;
    }

    /** "I1=0.3,I2=0.05" -> {I1=0.3, I2=0.05}. DataSeeder writes its recipes this way too. */
    static Map<String, Double> textToRecipe(String text) {
        Map<String, Double> recipe = new LinkedHashMap<>();
        if (text.isEmpty()) {
            return recipe;
        }
        for (String part : text.split(",")) {
            String[] pair = part.split("=");
            recipe.put(pair[0], Double.parseDouble(pair[1]));
        }
        return recipe;
    }
}
