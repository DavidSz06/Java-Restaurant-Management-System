package com.restaurant.model;

import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.PaymentMethod;
import com.restaurant.model.order.Bill;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillCalculationTest {

    private static final LocalDateTime NOON = LocalDateTime.of(2026, 12, 14, 12, 0);

    private Order newOrder() {
        return new Order("O1", "T1", "S2", NOON, OrderStatus.SERVED);
    }

    @Test
    void billAddsTaxPerLineAndAppliesDiscount() {
        Order order = newOrder();
        order.addItem(new OrderItem("M1", "Soup", 10.00, 0.11, 2, ""));
        order.addItem(new OrderItem("M7", "Beer", 8.00, 0.21, 1, ""));

        Bill b = Bill.create(order, 10, PaymentMethod.CARD, NOON);

        assertEquals(28.00, b.getSubtotal(), 0.001);
        assertEquals(3.88, b.getTaxAmount(), 0.001);
        assertEquals(28.69, b.getTotal(), 0.001);
        assertEquals(10.0, b.getDiscountPercent(), 0.001);
        assertEquals(PaymentMethod.CARD, b.getMethod());
    }

    @Test
    void zeroDiscountTotalIsSubtotalPlusTax() {
        Order order = newOrder();
        order.addItem(new OrderItem("M1", "Soup", 10.00, 0.11, 1, ""));

        assertEquals(11.10, Bill.create(order, 0, PaymentMethod.CASH, NOON).getTotal(), 0.001);
    }

    @Test
    void emptyOrderGivesZeroBill() {
        assertEquals(0.0, Bill.create(newOrder(), 0, PaymentMethod.CASH, NOON).getTotal(), 0.001);
    }
}
