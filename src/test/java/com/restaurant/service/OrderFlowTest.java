package com.restaurant.service;

import com.restaurant.AppContext;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.PaymentMethod;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.model.order.Bill;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderFlowTest {

    @TempDir
    Path dir;
    AppContext ctx;

    @BeforeEach
    void setUp() {
        ctx = new AppContext(dir);
        DataSeeder.seedIfEmpty(ctx);
    }

    /** An order for table T1 saved straight into the repository, so these tests do not need placeOrder. */
    private Order saveOrder(OrderStatus status) {
        Order order = new Order("O1", "T1", "S2", LocalDateTime.now().minusMinutes(30), status);
        order.addItem(new OrderItem("M1", "Tomato soup", 10.00, 0.11, 2, ""));
        order.addItem(new OrderItem("M7", "Beer", 8.00, 0.21, 1, ""));
        ctx.orderRepo.save(order);
        ctx.tables.seat("T1");
        return order;
    }

    @Test
    void kitchenStatusMovesInOrder() throws UnauthorizedActionException {
        saveOrder(OrderStatus.PENDING);
        ctx.auth.login("chef", "1234");
        ctx.orders.advanceStatus("O1");
        assertEquals(OrderStatus.PREPARING, ctx.orderRepo.findById("O1").getStatus());
        ctx.orders.advanceStatus("O1");
        assertEquals(OrderStatus.READY, ctx.orderRepo.findById("O1").getStatus());
        ctx.auth.login("waiter", "1234");
        ctx.orders.advanceStatus("O1");
        assertEquals(OrderStatus.SERVED, ctx.orderRepo.findById("O1").getStatus());
    }

    @Test
    void chefCannotServe() throws UnauthorizedActionException {
        saveOrder(OrderStatus.READY);
        ctx.auth.login("chef", "1234");
        assertThrows(UnauthorizedActionException.class, () -> ctx.orders.advanceStatus("O1"));
        assertEquals(OrderStatus.READY, ctx.orderRepo.findById("O1").getStatus());
    }

    @Test
    void waiterCannotCook() throws UnauthorizedActionException {
        saveOrder(OrderStatus.PENDING);
        ctx.auth.login("waiter", "1234");
        assertThrows(UnauthorizedActionException.class, () -> ctx.orders.advanceStatus("O1"));
    }

    @Test
    void servedOrderCannotAdvance() throws UnauthorizedActionException {
        saveOrder(OrderStatus.SERVED);
        ctx.auth.login("manager", "1234");
        assertThrows(IllegalStateException.class, () -> ctx.orders.advanceStatus("O1"));
    }

    @Test
    void onlyReadyOrdersCanBeServedEvenByTheManager() throws UnauthorizedActionException {
        saveOrder(OrderStatus.PREPARING);
        ctx.auth.login("manager", "1234");
        assertThrows(IllegalStateException.class, () -> ctx.orders.serve("O1"));
        assertEquals(OrderStatus.PREPARING, ctx.orderRepo.findById("O1").getStatus());
        Order order = ctx.orderRepo.findById("O1");
        order.setStatus(OrderStatus.READY);
        ctx.orderRepo.save(order);
        ctx.orders.serve("O1");
        assertEquals(OrderStatus.SERVED, ctx.orderRepo.findById("O1").getStatus());
    }

    @Test
    void chefCannotUseServe() throws UnauthorizedActionException {
        saveOrder(OrderStatus.READY);
        ctx.auth.login("chef", "1234");
        assertThrows(UnauthorizedActionException.class, () -> ctx.orders.serve("O1"));
    }

    @Test
    void payCreatesBillAndMarksPaid() throws UnauthorizedActionException {
        saveOrder(OrderStatus.SERVED);
        ctx.auth.login("waiter", "1234");
        Bill bill = ctx.orders.pay("O1", 10, PaymentMethod.CARD);
        assertEquals(28.69, bill.getTotal(), 0.001);
        Order paid = ctx.orderRepo.findById("O1");
        assertEquals(OrderStatus.PAID, paid.getStatus());
        assertEquals(28.69, paid.getBill().getTotal(), 0.001);
    }

    @Test
    void cannotPayTwice() throws UnauthorizedActionException {
        saveOrder(OrderStatus.SERVED);
        ctx.auth.login("waiter", "1234");
        ctx.orders.pay("O1", 0, PaymentMethod.CASH);
        assertThrows(IllegalStateException.class, () -> ctx.orders.pay("O1", 50, PaymentMethod.CARD));
        Bill bill = ctx.orderRepo.findById("O1").getBill();
        assertEquals(PaymentMethod.CASH, bill.getMethod());
        assertEquals(0, bill.getDiscountPercent(), 0.001);
    }

    @Test
    void unservedOrderCannotBePaid() throws UnauthorizedActionException {
        saveOrder(OrderStatus.READY);
        ctx.auth.login("waiter", "1234");
        assertThrows(IllegalStateException.class, () -> ctx.orders.pay("O1", 0, PaymentMethod.CASH));
        assertNull(ctx.orderRepo.findById("O1").getBill());
    }

    @Test
    void payFreesTable() throws UnauthorizedActionException {
        saveOrder(OrderStatus.SERVED);
        assertEquals(TableStatus.OCCUPIED, ctx.tableRepo.findById("T1").getStatus());
        ctx.auth.login("waiter", "1234");
        ctx.orders.pay("O1", 0, PaymentMethod.CASH);
        assertEquals(TableStatus.AVAILABLE, ctx.tableRepo.findById("T1").getStatus());
    }

    @Test
    void discountOutOfRangeRejected() throws UnauthorizedActionException {
        saveOrder(OrderStatus.SERVED);
        ctx.auth.login("waiter", "1234");
        assertThrows(IllegalArgumentException.class, () -> ctx.orders.pay("O1", 150, PaymentMethod.CASH));
        assertThrows(IllegalArgumentException.class, () -> ctx.orders.pay("O1", -5, PaymentMethod.CASH));
        assertEquals(OrderStatus.SERVED, ctx.orderRepo.findById("O1").getStatus());
    }

    @Test
    void chefCannotPay() throws UnauthorizedActionException {
        saveOrder(OrderStatus.SERVED);
        ctx.auth.login("chef", "1234");
        assertThrows(UnauthorizedActionException.class, () -> ctx.orders.pay("O1", 0, PaymentMethod.CASH));
    }

    @Test
    void makeItemSnapshotsTheMenu() {
        OrderItem item = ctx.orders.makeItem("M7", 3, " cold ");
        assertEquals("Beer", item.getName());
        assertEquals(8.00, item.getUnitPrice(), 0.001);
        assertEquals(0.21, item.getTaxRate(), 0.001);
        assertEquals("cold", item.getNotes());
        assertThrows(IllegalArgumentException.class, () -> ctx.orders.makeItem("M7", 0, ""));
        assertThrows(IllegalArgumentException.class, () -> ctx.orders.makeItem("M7", 1, "a;b"));
    }

    @Test
    void menuShowsOnlyAvailableItemsSortedByName() {
        MenuItem beer = ctx.menuRepo.findById("M7");
        beer.setAvailable(false);
        ctx.menuRepo.save(beer);
        List<MenuItem> menu = ctx.orders.getMenu();
        assertEquals(8, menu.size());
        assertEquals("Beef burger", menu.get(0).getName());
    }

    @Test
    void openOrdersLeaveOutPaidOnes() {
        saveOrder(OrderStatus.PAID);
        Order open = new Order("O2", "T2", "S2", LocalDateTime.now(), OrderStatus.PENDING);
        ctx.orderRepo.save(open);
        assertEquals(1, ctx.orders.getOpenOrders().size());
        assertEquals("O2", ctx.orders.getOpenOrders().get(0).getId());
        assertEquals(0, ctx.orders.getOpenOrdersForTable("T1").size());
    }
}
