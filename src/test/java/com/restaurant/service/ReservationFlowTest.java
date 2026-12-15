package com.restaurant.service;

import com.restaurant.AppContext;
import com.restaurant.exception.TableUnavailableException;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.dining.Reservation;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReservationFlowTest {

    private static final LocalDateTime EVENING = LocalDateTime.of(2026, 12, 14, 18, 0);

    @TempDir
    Path dir;
    AppContext ctx;

    @BeforeEach
    void setUp() {
        ctx = new AppContext(dir);
        DataSeeder.seedIfEmpty(ctx);
    }

    @Test
    void createSavesConfirmedReservation() throws Exception {
        ctx.auth.login("waiter", "1234");
        Reservation r = ctx.reservations.create(" Kiss Péter ", 2, "T1", EVENING, 120);
        assertEquals(ReservationStatus.CONFIRMED, r.getStatus());
        assertEquals("Kiss Péter", ctx.reservationRepo.findById(r.getId()).getCustomerName());
    }

    @Test
    void partyTooBigForTable() throws UnauthorizedActionException {
        ctx.auth.login("waiter", "1234");
        assertThrows(TableUnavailableException.class, () -> ctx.reservations.create("Big group", 8, "T1", EVENING, 120));
        assertEquals(0, ctx.reservationRepo.findAll().size());
    }

    @Test
    void nameWithSemicolonRejected() throws UnauthorizedActionException {
        ctx.auth.login("waiter", "1234");
        assertThrows(IllegalArgumentException.class, () -> ctx.reservations.create("Kiss;Péter", 2, "T1", EVENING, 120));
        assertThrows(IllegalArgumentException.class, () -> ctx.reservations.create("  ", 2, "T1", EVENING, 120));
    }

    @Test
    void chefCannotBook() throws UnauthorizedActionException {
        ctx.auth.login("chef", "1234");
        assertThrows(UnauthorizedActionException.class, () -> ctx.reservations.create("Kiss", 2, "T1", EVENING, 120));
    }

    @Test
    void seatingMarksTableOccupied() throws Exception {
        ctx.auth.login("waiter", "1234");
        Reservation r = ctx.reservations.create("Kiss", 2, "T1", EVENING, 120);
        ctx.reservations.seat(r.getId());
        assertEquals(TableStatus.OCCUPIED, ctx.tableRepo.findById("T1").getStatus());
        assertEquals(ReservationStatus.SEATED, ctx.reservationRepo.findById(r.getId()).getStatus());
    }

    @Test
    void seatingOccupiedTableThrows() throws Exception {
        ctx.auth.login("waiter", "1234");
        Reservation r = ctx.reservations.create("Kiss", 2, "T1", EVENING, 120);
        ctx.tables.seat("T1");
        assertThrows(TableUnavailableException.class, () -> ctx.reservations.seat(r.getId()));
        assertEquals(ReservationStatus.CONFIRMED, ctx.reservationRepo.findById(r.getId()).getStatus());
    }

    @Test
    void cancelledReservationLeavesUpcoming() throws Exception {
        ctx.auth.login("waiter", "1234");
        Reservation r = ctx.reservations.create("Kiss", 2, "T1", EVENING, 120);
        ctx.reservations.create("Nagy", 4, "T3", EVENING.minusHours(1), 60);
        assertEquals("Nagy", ctx.reservations.getUpcoming().get(0).getCustomerName());
        ctx.reservations.cancel(r.getId());
        assertEquals(1, ctx.reservations.getUpcoming().size());
    }

    @Test
    void reservedSoonWithinAnHour() {
        ctx.reservationRepo.save(new Reservation("R1", "Kiss", 2, "T1", EVENING, 120, ReservationStatus.CONFIRMED));
        assertTrue(ctx.tables.isReservedSoon("T1", EVENING.minusMinutes(60)));
        assertTrue(ctx.tables.isReservedSoon("T1", EVENING.plusMinutes(30)));
        assertFalse(ctx.tables.isReservedSoon("T1", EVENING.minusMinutes(61)));
        assertFalse(ctx.tables.isReservedSoon("T1", EVENING.plusMinutes(120)));
        assertFalse(ctx.tables.isReservedSoon("T2", EVENING));
    }
}
