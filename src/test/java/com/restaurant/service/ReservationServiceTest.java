package com.restaurant.service;

import com.restaurant.AppContext;
import com.restaurant.exception.ReservationConflictException;
import com.restaurant.exception.TableUnavailableException;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.dining.Reservation;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ReservationServiceTest {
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
    void overlappingSameTableThrows() throws UnauthorizedActionException, ReservationConflictException, TableUnavailableException {
        ctx.auth.login("waiter", "1234");
        ctx.reservations.create("Kiss Péter", 2, "T1", EVENING, 120);

        assertThrows(ReservationConflictException.class, () ->
                ctx.reservations.create("Nagy Anna", 2, "T1", EVENING.plusHours(1), 120)
        );

        assertEquals(1, ctx.reservationRepo.findAll().size());
    }

    @Test
    void touchingReservationsAreAllowed() throws UnauthorizedActionException, ReservationConflictException, TableUnavailableException {
        ctx.auth.login("waiter", "1234");
        Reservation r1 = ctx.reservations.create("Kiss Péter", 2, "T1", EVENING, 120);
        Reservation r2 = ctx.reservations.create("Nagy Anna", 2, "T1", EVENING.plusHours(2), 120);

        assertNotNull(r1);
        assertNotNull(r2);
        assertEquals(2, ctx.reservationRepo.findAll().size());
    }

    @Test
    void otherTableIsFine() throws UnauthorizedActionException, ReservationConflictException, TableUnavailableException {
        ctx.auth.login("waiter", "1234");
        Reservation r1 = ctx.reservations.create("Kiss Péter", 2, "T1", EVENING, 120);
        Reservation r2 = ctx.reservations.create("Nagy Anna", 2, "T2", EVENING, 120);

        assertNotNull(r1);
        assertNotNull(r2);
        assertEquals(2, ctx.reservationRepo.findAll().size());
    }

    @Test
    void cancelledDoesNotBlock() throws UnauthorizedActionException, ReservationConflictException, TableUnavailableException {
        ctx.auth.login("waiter", "1234");
        Reservation r1 = ctx.reservations.create("Kiss Péter", 2, "T1", EVENING, 120);
        ctx.reservations.cancel(r1.getId());

        Reservation r2 = ctx.reservations.create("Nagy Anna", 2, "T1", EVENING, 120);
        assertEquals(ReservationStatus.CONFIRMED, r2.getStatus());
    }

}
