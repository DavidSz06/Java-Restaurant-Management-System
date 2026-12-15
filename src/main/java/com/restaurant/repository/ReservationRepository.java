package com.restaurant.repository;

import com.restaurant.model.dining.Reservation;
import com.restaurant.model.enums.ReservationStatus;

import java.nio.file.Path;
import java.time.LocalDateTime;

/** reservations.txt: id;customerName;partySize;tableId;start;durationMinutes;status */
public class ReservationRepository extends TextFileRepository<Reservation> {

    public ReservationRepository(Path file) {
        super(file);
    }

    @Override
    protected String toLine(Reservation r) {
        return r.getId() + ";" + r.getCustomerName() + ";" + r.getPartySize() + ";" + r.getTableId() + ";"
                + r.getStart() + ";" + r.getDurationMinutes() + ";" + r.getStatus();
    }

    @Override
    protected Reservation fromLine(String[] f) {
        return new Reservation(f[0], f[1], Integer.parseInt(f[2]), f[3],
                LocalDateTime.parse(f[4]), Integer.parseInt(f[5]), ReservationStatus.valueOf(f[6]));
    }
}
