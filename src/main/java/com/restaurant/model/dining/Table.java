package com.restaurant.model.dining;

import com.restaurant.model.Identifiable;
import com.restaurant.model.enums.TableStatus;

public class Table implements Identifiable {
    private String id;
    private int number;
    private int seats;
    private TableStatus status;

    public Table(String id, int number, int seats, TableStatus status) {
        this.id = id;
        this.number = number;
        this.seats = seats;
        this.status = status;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }
}
