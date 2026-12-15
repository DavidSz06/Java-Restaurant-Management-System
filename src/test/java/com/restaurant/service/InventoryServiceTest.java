package com.restaurant.service;

import com.restaurant.AppContext;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest {

    @TempDir
    Path dir;
    AppContext ctx;

    @BeforeEach
    void setUp() {
        ctx = new AppContext(dir);
        DataSeeder.seedIfEmpty(ctx);
    }

    @Test
    void ingredientsAreSortedByName() {
        List<Ingredient> all = ctx.inventory.getAll();
        assertEquals("Beef", all.get(0).getName());
        assertEquals("Tomato", all.get(all.size() - 1).getName());
    }

    @Test
    void chefRestocksAndRowIsNoLongerLow() throws UnauthorizedActionException {
        ctx.auth.login("chef", "1234");
        assertTrue(ctx.ingredientRepo.findById("I5").isLow());
        ctx.inventory.restock("I5", 5);
        assertEquals(6.5, ctx.ingredientRepo.findById("I5").getQuantity(), 0.001);
        assertFalse(ctx.ingredientRepo.findById("I5").isLow());
    }

    @Test
    void restockRejectsZeroAndWaiter() throws UnauthorizedActionException {
        ctx.auth.login("chef", "1234");
        assertThrows(IllegalArgumentException.class, () -> ctx.inventory.restock("I5", 0));
        ctx.auth.login("waiter", "1234");
        assertThrows(UnauthorizedActionException.class, () -> ctx.inventory.restock("I5", 5));
    }
}
