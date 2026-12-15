package com.restaurant.service;

import com.restaurant.AppContext;
import com.restaurant.exception.InsufficientStockException;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderServiceTest {

    @TempDir
    Path dir;
    AppContext ctx;

    @BeforeEach
    void setUp() {
        ctx = new AppContext(dir);
        DataSeeder.seedIfEmpty(ctx);
    }

    @Test
    void placeOrderDeductsStock() throws Exception {
        ctx.auth.login("waiter", "1234");
        List<OrderItem> items = new ArrayList<>();
        items.add(ctx.orders.makeItem("M1", 2, ""));

        Order order = ctx.orders.placeOrder("T1", items);

        assertEquals(9.4, ctx.ingredientRepo.findById("I1").getQuantity(), 0.001);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(1, order.getItems().size());
        assertEquals(2, order.getItems().get(0).getQuantity());
        assertEquals(TableStatus.OCCUPIED, ctx.tableRepo.findById("T1").getStatus());
    }

    @Test
    void insufficientStockChangesNothing() throws Exception {
        ctx.auth.login("waiter", "1234");
        double initialTomato = ctx.ingredientRepo.findById("I1").getQuantity();
        double initialCheese = ctx.ingredientRepo.findById("I6").getQuantity();

        List<OrderItem> items = new ArrayList<>();
        items.add(ctx.orders.makeItem("M1", 1, ""));
        items.add(ctx.orders.makeItem("M6", 20, ""));

        assertThrows(InsufficientStockException.class, () -> ctx.orders.placeOrder("T1", items));

        assertEquals(initialTomato, ctx.ingredientRepo.findById("I1").getQuantity(), 0.001);
        assertEquals(initialCheese, ctx.ingredientRepo.findById("I6").getQuantity(), 0.001);
        assertEquals(0, ctx.orderRepo.findAll().size());
    }

    @Test
    void sharedIngredientIsCheckedInTotal() throws Exception {
        ctx.auth.login("waiter", "1234");
        double initialPotato = ctx.ingredientRepo.findById("I4").getQuantity();

        List<OrderItem> items = new ArrayList<>();
        items.add(ctx.orders.makeItem("M5", 40, ""));
        items.add(ctx.orders.makeItem("M2", 20, ""));

        assertThrows(InsufficientStockException.class, () -> ctx.orders.placeOrder("T1", items));

        assertEquals(initialPotato, ctx.ingredientRepo.findById("I4").getQuantity(), 0.001);
        assertEquals(0, ctx.orderRepo.findAll().size());
    }

    @Test
    void chefCannotPlaceOrder() throws Exception {
        ctx.auth.login("chef", "1234");
        List<OrderItem> items = new ArrayList<>();
        items.add(ctx.orders.makeItem("M1", 1, ""));

        assertThrows(UnauthorizedActionException.class, () -> ctx.orders.placeOrder("T1", items));
    }
}