package com.restaurant.exception;

public class ReservationConflictException extends Exception {
    public ReservationConflictException() { super(); }
    public ReservationConflictException(String message) {
        super(message);
    }
}
