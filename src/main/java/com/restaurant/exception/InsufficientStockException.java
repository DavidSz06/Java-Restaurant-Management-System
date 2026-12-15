package com.restaurant.exception;

public class InsufficientStockException extends Exception {
    public InsufficientStockException() { super(); }
    public InsufficientStockException(String message) {
        super(message);
    }
}
