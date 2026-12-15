package com.restaurant.model.order;

import com.restaurant.model.Identifiable;
import com.restaurant.model.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order implements Identifiable {
    private String id;
    private String tableId;
    private String waiterId;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private List<OrderItem> items;
    private Bill bill;

    public Order(String id, String tableId, String waiterId, LocalDateTime createdAt, OrderStatus status) {
        this.id = id;
        this.tableId = tableId;
        this.waiterId = waiterId;
        this.createdAt = createdAt;
        this.status = status;
        this.items = new ArrayList<>();
        this.bill = null;
    }

    public double getSubtotal() {
        double sum = 0;
        for(OrderItem item : items) {
            sum += item.getLineTotal();
        }
        return sum;
    }

    public void addItem(OrderItem item) {
        items.add(item);
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public String getWaiterId() {
        return waiterId;
    }

    public void setWaiterId(String waiterId) {
        this.waiterId = waiterId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Bill getBill() {
        return bill;
    }

    public void setBill(Bill bill) {
        this.bill = bill;
    }
}
