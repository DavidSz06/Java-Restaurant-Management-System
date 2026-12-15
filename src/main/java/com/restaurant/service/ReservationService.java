package com.restaurant.service;

import com.restaurant.exception.ReservationConflictException;
import com.restaurant.exception.TableUnavailableException;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.dining.Reservation;
import com.restaurant.model.dining.Table;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.model.enums.Role;
import com.restaurant.repository.Repository;
import com.restaurant.repository.TextFileRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Booking tables ahead, seating the guests when they arrive, cancelling. */
public class ReservationService {
    private final Repository<Reservation> reservationRepo;
    private final Repository<Table> tableRepo;
    private final TableService tables;
    private final AuthService auth;

    public ReservationService(Repository<Reservation> reservationRepo, Repository<Table> tableRepo,
                              TableService tables, AuthService auth) {
        this.reservationRepo = reservationRepo;
        this.tableRepo = tableRepo;
        this.tables = tables;
        this.auth = auth;
    }

    public Reservation create(String customerName, int partySize, String tableId, LocalDateTime start,
                              int durationMinutes)
            throws ReservationConflictException, TableUnavailableException, UnauthorizedActionException {
        auth.require(Role.WAITER);
        String name = TextFileRepository.checkText(customerName);
        if (name.isEmpty()) {
            throw new IllegalArgumentException("The customer's name is required");
        }
        if (partySize < 1 || durationMinutes < 1) {
            throw new IllegalArgumentException("Party size and duration must be at least 1");
        }
        Table table = tableRepo.findById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("No table " + tableId);
        }
        if (partySize > table.getSeats()) {
            throw new TableUnavailableException("Table " + table.getNumber() + " has only " + table.getSeats() + " seats");
        }
        Reservation reservation = new Reservation(reservationRepo.nextId("R"), name, partySize, tableId, start,
                durationMinutes, ReservationStatus.CONFIRMED);

        for (Reservation existing : reservationRepo.findAll()) {
            if (overlaps(existing, reservation)) {
                throw new ReservationConflictException("Table already booked " + existing.getStart() + " - " + existing.getEnd());
            }
        }
        for(Reservation res : reservationRepo.findAll()) {
            if(overlaps(reservation, res)) {
                throw new ReservationConflictException("Table already booked from " + res.getStart() + " to " + res.getEnd());
            }
        }

        reservationRepo.save(reservation);
        return reservation;
    }

    /** Same table, both still active (CONFIRMED or SEATED), and the two time ranges intersect. */
    public boolean overlaps(Reservation a, Reservation b) {
        if (!a.getTableId().equals(b.getTableId())) {
            return false;
        }
        
        boolean aActive = a.getStatus() == ReservationStatus.CONFIRMED || a.getStatus() == ReservationStatus.SEATED;
        boolean bActive = b.getStatus() == ReservationStatus.CONFIRMED || b.getStatus() == ReservationStatus.SEATED;
        if (!aActive || !bActive) {
            return false;
        }

        return a.getStart().isBefore(b.getEnd()) && b.getStart().isBefore(a.getEnd());
    }

    public void seat(String reservationId) throws TableUnavailableException, UnauthorizedActionException {
        auth.require(Role.WAITER);
        tables.seatReservation(reservationId);
    }

    public void cancel(String reservationId) throws UnauthorizedActionException {
        auth.require(Role.WAITER);
        Reservation reservation = reservationRepo.findById(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("No reservation " + reservationId);
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepo.save(reservation);
    }

    /** CONFIRMED and SEATED reservations, earliest first. */
    public List<Reservation> getUpcoming() {
        List<Reservation> upcoming = new ArrayList<>();
        for (Reservation r : reservationRepo.findAll()) {
            if (r.getStatus() == ReservationStatus.CONFIRMED || r.getStatus() == ReservationStatus.SEATED) {
                upcoming.add(r);
            }
        }
        Collections.sort(upcoming, new Comparator<Reservation>() {
            @Override
            public int compare(Reservation a, Reservation b) {
                return a.getStart().compareTo(b.getStart());
            }
        });
        return upcoming;
    }
}
