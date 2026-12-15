package com.restaurant.exception;

public class TableUnavailableException extends Exception {
    public TableUnavailableException() { super(); }
    public TableUnavailableException(String message) {
        super(message);
    }
}
