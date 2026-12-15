package com.restaurant.model.order;

import com.restaurant.model.enums.PaymentMethod;

import java.time.LocalDateTime;

public class Bill {
    private double subtotal;
    private double taxAmount;
    private double discountPercent;
    private double total;
    private PaymentMethod method;
    private LocalDateTime paidAt;

    public Bill(double subtotal, double taxAmount, double discountPercent, double total, PaymentMethod method, LocalDateTime paidAt) {
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.discountPercent = discountPercent;
        this.total = total;
        this.method = method;
        this.paidAt = paidAt;
    }

    public static Bill create(Order order, double discountPercent, PaymentMethod method, LocalDateTime paidAt) {
        double subtotal = order.getSubtotal();
        subtotal = Math.round(subtotal * 100) / 100.0;

        double taxAmount = 0;
        for(OrderItem item : order.getItems()) {
            taxAmount += item.getLineTotal() * item.getTaxRate();
        }
        taxAmount = Math.round(taxAmount * 100) / 100.0;

        double total = (subtotal + taxAmount) * (1 - discountPercent / 100.0);
        total = Math.round(total * 100) / 100.0;

        return new Bill(subtotal, taxAmount, discountPercent, total, method, paidAt);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }
}
