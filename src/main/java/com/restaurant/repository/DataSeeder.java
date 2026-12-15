package com.restaurant.repository;

import com.restaurant.AppContext;
import com.restaurant.model.dining.Table;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.model.menu.DrinkItem;
import com.restaurant.model.menu.FoodItem;
import com.restaurant.model.user.Chef;
import com.restaurant.model.user.Manager;
import com.restaurant.model.user.Waiter;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.service.AuthService;

/**
 * Fills an empty storage with demo data, so the app can be shown right after the first start.
 * It saves through the Repository interface, so it works with any storage behind it.
 */
public class DataSeeder {

    public static final String DEMO_PASSWORD = "1234";

    public static void seedIfEmpty(AppContext ctx) {
        if (!ctx.staffRepo.findAll().isEmpty()) {
            return;
        }
        String hash = AuthService.hash(DEMO_PASSWORD);
        ctx.staffRepo.save(new Manager("S1", "Anna Kovács", "manager", hash, 5000, 1000));
        ctx.staffRepo.save(new Waiter("S2", "Bence Tóth", "waiter", hash, 3000, 400));
        ctx.staffRepo.save(new Chef("S3", "Csaba Nagy", "chef", hash, 4000, 10, 25));

        ctx.ingredientRepo.save(new Ingredient("I1", "Tomato", "kg", 10, 2));
        ctx.ingredientRepo.save(new Ingredient("I2", "Onion", "kg", 5, 1));
        ctx.ingredientRepo.save(new Ingredient("I3", "Beef", "kg", 8, 2));
        ctx.ingredientRepo.save(new Ingredient("I4", "Potato", "kg", 15, 3));
        ctx.ingredientRepo.save(new Ingredient("I5", "Flour", "kg", 1.5, 2));
        ctx.ingredientRepo.save(new Ingredient("I6", "Cheese", "kg", 0.8, 1));
        ctx.ingredientRepo.save(new Ingredient("I7", "Beer", "bottle", 48, 12));
        ctx.ingredientRepo.save(new Ingredient("I8", "Lemon", "pcs", 20, 5));

        food("M1", "Tomato soup", 10.00, "I1=0.3,I2=0.05", true, ctx);
        food("M2", "Goulash", 14.50, "I3=0.25,I4=0.2,I2=0.05", false, ctx);
        food("M3", "Beef burger", 16.00, "I3=0.2,I6=0.05,I5=0.1", false, ctx);
        food("M4", "Margherita pizza", 13.00, "I5=0.25,I1=0.15,I6=0.1", true, ctx);
        food("M5", "Fried potatoes", 6.00, "I4=0.3", true, ctx);
        food("M6", "Cheese pasta", 11.00, "I5=0.15,I6=0.08", true, ctx);
        ctx.menuRepo.save(new DrinkItem("M7", "Beer", 8.00, MenuRepository.textToRecipe("I7=1.0"), true));
        ctx.menuRepo.save(new DrinkItem("M8", "Lemonade", 5.50, MenuRepository.textToRecipe("I8=0.5"), false));
        ctx.menuRepo.save(new DrinkItem("M9", "Mineral water", 3.00, MenuRepository.textToRecipe(""), false));

        int[] seats = {2, 2, 4, 4, 6, 8};
        for (int i = 0; i < seats.length; i++) {
            ctx.tableRepo.save(new Table("T" + (i + 1), i + 1, seats[i], TableStatus.AVAILABLE));
        }
    }

    private static void food(String id, String name, double price, String recipe, boolean vegetarian, AppContext ctx) {
        ctx.menuRepo.save(new FoodItem(id, name, price, MenuRepository.textToRecipe(recipe), vegetarian));
    }
}
