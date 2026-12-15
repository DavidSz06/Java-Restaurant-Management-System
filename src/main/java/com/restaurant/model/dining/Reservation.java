package com.restaurant.model.dining;

import com.restaurant.model.Identifiable;
import com.restaurant.model.enums.ReservationStatus;

import java.time.LocalDateTime;

public class Reservation implements Identifiable {
    private String id;
    private String customerName;
    private int partySize;
    private String tableId;
    private LocalDateTime start;
    private int durationMinutes;
    private ReservationStatus status;

    public Reservation(String id, String customerName, int partySize, String tableId,
                              LocalDateTime start, int durationMinutes, ReservationStatus status) {
        this.id = id;
        this.status = status;
        this.durationMinutes = durationMinutes;
        this.start = start;
        this.tableId = tableId;
        this.partySize = partySize;
        this.customerName = customerName;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getPartySize() {
        return partySize;
    }

    public void setPartySize(int partySize) {
        this.partySize = partySize;
    }

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return start.plusMinutes(durationMinutes);
    }

    public void setStart(LocalDateTime start) {
        this.start = start;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}
