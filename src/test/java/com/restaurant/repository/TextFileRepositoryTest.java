package com.restaurant.repository;

import com.restaurant.AppContext;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.PaymentMethod;
import com.restaurant.model.enums.Role;
import com.restaurant.model.menu.FoodItem;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.model.order.Bill;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
import com.restaurant.model.user.Chef;
import com.restaurant.model.user.Manager;
import com.restaurant.model.user.Staff;
import com.restaurant.model.user.Waiter;
import com.restaurant.model.warehouse.Ingredient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TextFileRepositoryTest {

    private static final LocalDateTime NOON = LocalDateTime.of(2026, 12, 14, 12, 0);

    @TempDir
    Path dir;

    @Test
    void savedItemsSurviveReload() {
        IngredientRepository repo = new IngredientRepository(dir.resolve("ingredients.txt"));
        repo.save(new Ingredient("I1", "Tomato", "kg", 10.5, 2));
        repo.save(new Ingredient("I2", "Onion", "kg", 5, 1));

        IngredientRepository reloaded = new IngredientRepository(dir.resolve("ingredients.txt"));
        assertEquals(2, reloaded.findAll().size());
        assertEquals(10.5, reloaded.findById("I1").getQuantity(), 0.001);
    }

    @Test
    void orderWithItemsAndBillRoundTrips() {
        Order order = new Order("O1", "T1", "S2", NOON, OrderStatus.SERVED);
        order.addItem(new OrderItem("M1", "Soup", 10.00, 0.11, 2, "no onion"));
        order.addItem(new OrderItem("M7", "Beer", 8.00, 0.21, 1, ""));
        order.setBill(Bill.create(order, 10, PaymentMethod.CARD, NOON));
        order.setStatus(OrderStatus.PAID);
        new OrderRepository(dir.resolve("orders.txt")).save(order);

        Order loaded = new OrderRepository(dir.resolve("orders.txt")).findById("O1");
        assertEquals(28.00, loaded.getSubtotal(), 0.001);
        assertEquals("no onion", loaded.getItems().get(0).getNotes());
        assertEquals("", loaded.getItems().get(1).getNotes());
        assertEquals(28.69, loaded.getBill().getTotal(), 0.001);
        assertEquals(PaymentMethod.CARD, loaded.getBill().getMethod());
        assertEquals(OrderStatus.PAID, loaded.getStatus());
    }

    @Test
    void orderWithoutBillOrItemsRoundTrips() {
        new OrderRepository(dir.resolve("orders.txt")).save(new Order("O2", "T3", "S2", NOON, OrderStatus.PENDING));

        Order loaded = new OrderRepository(dir.resolve("orders.txt")).findById("O2");
        assertNull(loaded.getBill());
        assertEquals(0, loaded.getItems().size());
        assertEquals(NOON, loaded.getCreatedAt());
    }

    @Test
    void menuItemWithRecipeRoundTrips() {
        Map<String, Double> recipe = new HashMap<>();
        recipe.put("I1", 0.3);
        recipe.put("I2", 0.05);
        FoodItem soup = new FoodItem("M1", "Tomato soup", 10.00, recipe, true);
        soup.setAvailable(false);
        new MenuRepository(dir.resolve("menu.txt")).save(soup);

        MenuItem loaded = new MenuRepository(dir.resolve("menu.txt")).findById("M1");
        assertTrue(loaded instanceof FoodItem);
        assertTrue(((FoodItem) loaded).isVegetarian());
        assertFalse(loaded.isAvailable());
        assertEquals(2, loaded.getRecipe().size());
        assertEquals(0.05, loaded.getRecipe().get("I2"), 0.0001);
    }

    @Test
    void badLineIsSkipped() throws IOException {
        Files.writeString(dir.resolve("ingredients.txt"), "I1;Tomato;kg;10.0;2.0\ngarbage\n");
        assertEquals(1, new IngredientRepository(dir.resolve("ingredients.txt")).findAll().size());
    }

    @Test
    void checkTextRejectsSeparators() {
        assertThrows(IllegalArgumentException.class, () -> TextFileRepository.checkText("a;b"));
        assertThrows(IllegalArgumentException.class, () -> TextFileRepository.checkText("a|b"));
        assertThrows(IllegalArgumentException.class, () -> TextFileRepository.checkText("a#b"));
        assertThrows(IllegalArgumentException.class, () -> TextFileRepository.checkText("a\nb"));
        assertEquals("ok", TextFileRepository.checkText(" ok "));
    }

    @Test
    void nextIdCountsFromHighest() {
        IngredientRepository repo = new IngredientRepository(dir.resolve("ingredients.txt"));
        repo.save(new Ingredient("I1", "Tomato", "kg", 10, 2));
        repo.save(new Ingredient("I7", "Beer", "bottle", 48, 12));
        assertEquals("I8", repo.nextId("I"));
    }

    @Test
    void staffRoundTrips() {
        StaffRepository repo = new StaffRepository(dir.resolve("staff.txt"));
        repo.save(new Manager("S1", "Anna", "manager", "h1", 5000, 1000));
        repo.save(new Waiter("S2", "Bence", "waiter", "h2", 3000, 400));
        Chef chef = new Chef("S3", "Csaba", "chef", "h3", 4000, 10, 25);
        chef.setActive(false);
        repo.save(chef);

        StaffRepository reloaded = new StaffRepository(dir.resolve("staff.txt"));
        Staff manager = reloaded.findById("S1");
        assertEquals(Role.MANAGER, manager.getRole());
        assertEquals(6000, manager.calculateMonthlySalary(), 0.001);
        assertEquals(Role.WAITER, reloaded.findById("S2").getRole());
        assertEquals(3400, reloaded.findById("S2").calculateMonthlySalary(), 0.001);
        Staff loadedChef = reloaded.findById("S3");
        assertEquals(Role.CHEF, loadedChef.getRole());
        assertEquals(4250, loadedChef.calculateMonthlySalary(), 0.001);
        assertFalse(loadedChef.isActive());
        assertEquals("chef", loadedChef.getUsername());
        assertEquals("h3", loadedChef.getPasswordHash());
    }

    @Test
    void seederCreatesLoginableData() {
        DataSeeder.seedIfEmpty(new AppContext(dir));
        assertEquals(3, new StaffRepository(dir.resolve("staff.txt")).findAll().size());
        assertEquals(9, new MenuRepository(dir.resolve("menu.txt")).findAll().size());
        assertEquals(6, new TableRepository(dir.resolve("tables.txt")).findAll().size());

        DataSeeder.seedIfEmpty(new AppContext(dir));
        assertEquals(3, new StaffRepository(dir.resolve("staff.txt")).findAll().size());
        assertEquals(8, new IngredientRepository(dir.resolve("ingredients.txt")).findAll().size());
    }
}
