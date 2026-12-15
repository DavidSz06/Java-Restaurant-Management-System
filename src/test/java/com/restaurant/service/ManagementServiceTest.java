package com.restaurant.service;

import com.restaurant.AppContext;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.dining.Reservation;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.model.enums.Role;
import com.restaurant.model.menu.DrinkItem;
import com.restaurant.model.menu.FoodItem;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.model.order.Order;
import com.restaurant.model.user.Chef;
import com.restaurant.model.user.Staff;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ManagementServiceTest {

    @TempDir
    Path dir;
    AppContext ctx;

    @BeforeEach
    void setUp() throws UnauthorizedActionException {
        ctx = new AppContext(dir);
        DataSeeder.seedIfEmpty(ctx);
        ctx.auth.login("manager", "1234");
    }

    @Test
    void onlyTheManagerMayManage() throws UnauthorizedActionException {
        ctx.auth.login("waiter", "1234");
        assertThrows(UnauthorizedActionException.class,
                () -> ctx.management.saveTable(null, 7, 4));
        assertThrows(UnauthorizedActionException.class, () -> ctx.management.deleteIngredient("I8"));
    }

    @Test
    void newStaffMemberCanLogIn() throws UnauthorizedActionException {
        Staff s = ctx.management.saveStaff(null, Role.WAITER, "Dóra Kiss", "dora", "secret", 3100, 250, 0, true);
        assertEquals("S4", s.getId());
        ctx.auth.logout();
        assertEquals(Role.WAITER, ctx.auth.login("dora", "secret").getRole());
    }

    @Test
    void editingKeepsThePasswordWhenLeftEmptyAndCanChangeTheRole() throws UnauthorizedActionException {
        ctx.management.saveStaff("S2", Role.CHEF, "Bence Tóth", "waiter", "", 3500, 5, 30, true);
        Staff changed = ctx.staffRepo.findById("S2");
        assertTrue(changed instanceof Chef);
        assertEquals(3650, changed.calculateMonthlySalary(), 0.001);
        ctx.auth.logout();
        assertSame(Role.CHEF, ctx.auth.login("waiter", "1234").getRole());
    }

    @Test
    void staffRulesAreChecked() {
        assertThrows(IllegalArgumentException.class,
                () -> ctx.management.saveStaff(null, Role.CHEF, "Other", "chef", "x", 1000, 0, 0, true));
        assertThrows(IllegalArgumentException.class,
                () -> ctx.management.saveStaff(null, Role.CHEF, "New", "new", "", 1000, 0, 0, true));
        assertThrows(IllegalArgumentException.class,
                () -> ctx.management.saveStaff(null, Role.CHEF, "New", "new", "x", -1, 0, 0, true));
        assertThrows(IllegalArgumentException.class,
                () -> ctx.management.saveStaff("S1", Role.MANAGER, "Anna", "manager", "", 5000, 0, 0, false));
        assertThrows(IllegalArgumentException.class,
                () -> ctx.management.saveStaff("S1", Role.WAITER, "Anna", "manager", "", 5000, 0, 0, true));
    }

    @Test
    void menuItemWithRecipeIsCreatedEditedAndDeleted() throws UnauthorizedActionException {
        Map<String, Double> recipe = new LinkedHashMap<>();
        recipe.put("I8", 1.0);
        MenuItem tea = ctx.management.saveMenuItem(null, false, "Lemon tea", 6.5, false, true, recipe);
        assertTrue(tea instanceof DrinkItem);
        assertEquals("M10", tea.getId());

        MenuItem changed = ctx.management.saveMenuItem("M10", true, "Lemon cake", 9.0, true, false, recipe);
        assertTrue(changed instanceof FoodItem);
        assertEquals(9.0, ctx.menuRepo.findById("M10").getPrice(), 0.001);
        assertFalse(ctx.menuRepo.findById("M10").isAvailable());

        ctx.management.deleteMenuItem("M10");
        assertNull(ctx.menuRepo.findById("M10"));
    }

    @Test
    void menuRulesAreChecked() {
        Map<String, Double> unknown = new LinkedHashMap<>();
        unknown.put("I99", 1.0);
        assertThrows(IllegalArgumentException.class,
                () -> ctx.management.saveMenuItem(null, true, "Ghost", 5, false, true, unknown));
        Map<String, Double> none = new LinkedHashMap<>();
        assertThrows(IllegalArgumentException.class,
                () -> ctx.management.saveMenuItem(null, true, "Free food", 0, false, true, none));
        assertThrows(IllegalArgumentException.class,
                () -> ctx.management.saveMenuItem(null, true, "Bad;name", 5, false, true, none));
    }

    @Test
    void tablesAreCreatedEditedAndDeleted() throws UnauthorizedActionException {
        assertEquals("T7", ctx.management.saveTable(null, 7, 10).getId());
        ctx.management.saveTable("T7", 9, 12);
        assertEquals(9, ctx.tableRepo.findById("T7").getNumber());
        assertEquals(12, ctx.tableRepo.findById("T7").getSeats());
        ctx.management.deleteTable("T7");
        assertNull(ctx.tableRepo.findById("T7"));
    }

    @Test
    void tableRulesAreChecked() {
        assertThrows(IllegalArgumentException.class, () -> ctx.management.saveTable(null, 1, 4));
        assertThrows(IllegalArgumentException.class, () -> ctx.management.saveTable(null, 7, 0));
        ctx.tables.seat("T1");
        assertThrows(IllegalStateException.class, () -> ctx.management.deleteTable("T1"));
        ctx.reservationRepo.save(new Reservation("R1", "Kiss", 2, "T2", LocalDateTime.now().plusDays(1), 60,
                ReservationStatus.CONFIRMED));
        assertThrows(IllegalStateException.class, () -> ctx.management.deleteTable("T2"));
        ctx.orderRepo.save(new Order("O1", "T3", "S2", LocalDateTime.now(), OrderStatus.PENDING));
        assertThrows(IllegalStateException.class, () -> ctx.management.deleteTable("T3"));
    }

    @Test
    void ingredientsAreCreatedEditedAndDeleted() throws UnauthorizedActionException {
        Ingredient rice = ctx.management.saveIngredient(null, "Rice", "kg", 10, 2);
        assertEquals("I9", rice.getId());
        ctx.management.saveIngredient("I9", "Basmati rice", "kg", 12, 3);
        assertEquals("Basmati rice", ctx.ingredientRepo.findById("I9").getName());
        assertEquals(12, ctx.ingredientRepo.findById("I9").getQuantity(), 0.001);
        ctx.management.deleteIngredient("I9");
        assertNull(ctx.ingredientRepo.findById("I9"));
    }

    @Test
    void ingredientUsedInARecipeCannotBeDeleted() {
        assertThrows(IllegalStateException.class, () -> ctx.management.deleteIngredient("I1"));
        assertNotNull(ctx.ingredientRepo.findById("I1"));
        assertThrows(IllegalArgumentException.class, () -> ctx.management.saveIngredient(null, "Salt", "kg", -1, 0));
    }

    @Test
    void listsAreSorted() {
        assertEquals("Anna Kovács", ctx.management.getStaff().get(0).getName());
        assertEquals("Beef burger", ctx.management.getMenuItems().get(0).getName());
        assertEquals(1, ctx.management.getTables().get(0).getNumber());
    }
}
