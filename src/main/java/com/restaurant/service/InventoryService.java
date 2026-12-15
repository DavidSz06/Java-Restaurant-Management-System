package com.restaurant.service;

import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.enums.Role;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.repository.Repository;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** The warehouse: list the ingredients, restock them. */
public class InventoryService {

    private final Repository<Ingredient> ingredientRepo;
    private final AuthService auth;

    public InventoryService(Repository<Ingredient> ingredientRepo, AuthService auth) {
        this.ingredientRepo = ingredientRepo;
        this.auth = auth;
    }

    public List<Ingredient> getAll() {
        List<Ingredient> all = ingredientRepo.findAll();
        Collections.sort(all, new Comparator<Ingredient>() {
            @Override
            public int compare(Ingredient a, Ingredient b) {
                return a.getName().compareTo(b.getName());
            }
        });
        return all;
    }

    public void restock(String ingredientId, double amount) throws UnauthorizedActionException {
        auth.require(Role.CHEF);
        if (amount <= 0) {
            throw new IllegalArgumentException("The amount must be more than 0");
        }
        Ingredient ingredient = ingredientRepo.findById(ingredientId);
        if (ingredient == null) {
            throw new IllegalArgumentException("No ingredient " + ingredientId);
        }
        ingredient.addStock(amount);
        ingredientRepo.save(ingredient);
    }
}
