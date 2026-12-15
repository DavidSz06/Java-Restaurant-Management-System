package com.restaurant.repository;

import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.PaymentMethod;
import com.restaurant.model.order.Bill;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;

import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * orders.txt: id;tableId;waiterId;createdAt;status;items;bill
 * items: joined by '#', each one menuItemId|name|unitPrice|taxRate|qty|notes
 * bill:  subtotal|tax|discount|total|method|paidAt, or "-" while unpaid
 * This is why user text may not contain ; | or # (see checkText).
 */
public class OrderRepository extends TextFileRepository<Order> {

    private static final String NO_BILL = "-";

    public OrderRepository(Path file) {
        super(file);
    }

    @Override
    protected String toLine(Order o) {
        String items = "";
        for (OrderItem i : o.getItems()) {
            if (!items.isEmpty()) {
                items += "#";
            }
            items += i.getMenuItemId() + "|" + i.getName() + "|" + i.getUnitPrice() + "|" + i.getTaxRate() + "|"
                    + i.getQuantity() + "|" + i.getNotes();
        }
        String bill = NO_BILL;
        Bill b = o.getBill();
        if (b != null) {
            bill = b.getSubtotal() + "|" + b.getTaxAmount() + "|" + b.getDiscountPercent() + "|" + b.getTotal() + "|"
                    + b.getMethod() + "|" + b.getPaidAt();
        }
        return o.getId() + ";" + o.getTableId() + ";" + o.getWaiterId() + ";" + o.getCreatedAt() + ";"
                + o.getStatus() + ";" + items + ";" + bill;
    }

    @Override
    protected Order fromLine(String[] f) {
        Order order = new Order(f[0], f[1], f[2], LocalDateTime.parse(f[3]), OrderStatus.valueOf(f[4]));
        if (!f[5].isEmpty()) {
            for (String part : f[5].split("#")) {
                String[] i = part.split("\\|", -1);
                order.addItem(new OrderItem(i[0], i[1], Double.parseDouble(i[2]), Double.parseDouble(i[3]),
                        Integer.parseInt(i[4]), i[5]));
            }
        }
        if (!f[6].equals(NO_BILL)) {
            String[] b = f[6].split("\\|");
            order.setBill(new Bill(Double.parseDouble(b[0]), Double.parseDouble(b[1]), Double.parseDouble(b[2]),
                    Double.parseDouble(b[3]), PaymentMethod.valueOf(b[4]), LocalDateTime.parse(b[5])));
        }
        return order;
    }
}
