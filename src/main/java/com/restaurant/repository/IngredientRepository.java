package com.restaurant.repository;

import com.restaurant.model.warehouse.Ingredient;

import java.nio.file.Path;

/** ingredients.txt: id;name;unit;quantity;minQuantity */
public class IngredientRepository extends TextFileRepository<Ingredient> {

    public IngredientRepository(Path file) {
        super(file);
    }

    @Override
    protected String toLine(Ingredient i) {
        return i.getId() + ";" + i.getName() + ";" + i.getUnit() + ";" + i.getQuantity() + ";" + i.getMinQuantity();
    }

    @Override
    protected Ingredient fromLine(String[] f) {
        return new Ingredient(f[0], f[1], f[2], Double.parseDouble(f[3]), Double.parseDouble(f[4]));
    }
}
