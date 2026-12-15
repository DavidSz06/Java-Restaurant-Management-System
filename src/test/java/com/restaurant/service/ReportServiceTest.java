package com.restaurant.service;

import com.restaurant.AppContext;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.PaymentMethod;
import com.restaurant.model.order.Bill;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);

    @TempDir
    Path dir;
    AppContext ctx;

    @BeforeEach
    void setUp() {
        ctx = new AppContext(dir);
        ctx.orderRepo.save(paidOrder("O1", DAY.atTime(13, 0), 2));
        ctx.orderRepo.save(paidOrder("O2", DAY.minusDays(1).atTime(20, 0), 4));
        Order unpaid = new Order("O3", "T3", "S2", DAY.atTime(14, 0), OrderStatus.SERVED);
        unpaid.addItem(new OrderItem("M1", "Tomato soup", 10.00, 0.11, 5, ""));
        ctx.orderRepo.save(unpaid);
    }

    /** "soups" tomato soups and 1 beer, paid at paidAt with no discount. */
    private Order paidOrder(String id, LocalDateTime paidAt, int soups) {
        Order order = new Order(id, "T1", "S2", paidAt.minusHours(1), OrderStatus.PAID);
        order.addItem(new OrderItem("M1", "Tomato soup", 10.00, 0.11, soups, ""));
        order.addItem(new OrderItem("M7", "Beer", 8.00, 0.21, 1, ""));
        order.setBill(Bill.create(order, 0, PaymentMethod.CASH, paidAt));
        return order;
    }

    @Test
    void revenueCountsOnlyBillsPaidThatDay() {
        assertEquals(31.88, ctx.reports.revenueOn(DAY), 0.001);
        assertEquals(0, ctx.reports.revenueOn(DAY.plusDays(1)), 0.001);
    }

    @Test
    void countsItemsOfPaidOrdersOnly() {
        Map<String, Integer> counts = ctx.reports.itemCountsOn(DAY);
        assertEquals(2, counts.size());
        assertEquals(2, counts.get("Tomato soup"));
        assertEquals(1, counts.get("Beer"));
    }
}
