package com.restaurant.service;

import com.restaurant.exception.TableUnavailableException;
import com.restaurant.model.dining.Reservation;
import com.restaurant.model.dining.Table;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.repository.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Table states. seat(...) is the only place in the program that makes a table OCCUPIED.
 * "Reserved" is never stored: it is worked out from the reservations whenever it is asked.
 */
public class TableService {

    /** A table counts as "reserved soon" this many minutes before a reservation starts. */
    public static final int RESERVED_SOON_MINUTES = 60;

    private final Repository<Table> tableRepo;
    private final Repository<Reservation> reservationRepo;

    public TableService(Repository<Table> tableRepo, Repository<Reservation> reservationRepo) {
        this.tableRepo = tableRepo;
        this.reservationRepo = reservationRepo;
    }

    public List<Table> getAll() {
        List<Table> all = tableRepo.findAll();
        Collections.sort(all, new Comparator<Table>() {
            @Override
            public int compare(Table a, Table b) {
                return Integer.compare(a.getNumber(), b.getNumber());
            }
        });
        return all;
    }

    /** True if a CONFIRMED reservation is running at now, or starts within the next hour. */
    public boolean isReservedSoon(String tableId, LocalDateTime now) {
        LocalDateTime soon = now.plusMinutes(RESERVED_SOON_MINUTES);
        for (Reservation r : reservationRepo.findAll()) {
            if (r.getTableId().equals(tableId) && r.getStatus() == ReservationStatus.CONFIRMED) {
                boolean running = !r.getStart().isAfter(now) && now.isBefore(r.getEnd());
                boolean startsSoon = r.getStart().isAfter(now) && !r.getStart().isAfter(soon);
                if (running || startsSoon) {
                    return true;
                }
            }
        }
        return false;
    }

    public void seat(String tableId) {
        setStatus(tableId, TableStatus.OCCUPIED);
    }

    public void free(String tableId) {
        setStatus(tableId, TableStatus.AVAILABLE);
    }

    /** Seats the guests of a reservation: the reservation becomes SEATED, the table OCCUPIED. */
    public void seatReservation(String reservationId) throws TableUnavailableException {
        Reservation reservation = reservationRepo.findById(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("No reservation " + reservationId);
        }
        Table table = find(reservation.getTableId());
        if (table.getStatus() == TableStatus.OCCUPIED) {
            throw new TableUnavailableException("Table " + table.getNumber() + " is still occupied");
        }
        reservation.setStatus(ReservationStatus.SEATED);
        reservationRepo.save(reservation);
        seat(table.getId());
    }

    private void setStatus(String tableId, TableStatus status) {
        Table table = find(tableId);
        table.setStatus(status);
        tableRepo.save(table);
    }

    private Table find(String tableId) {
        Table table = tableRepo.findById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("No table " + tableId);
        }
        return table;
    }
}
