package com.restaurant.repository;

import com.restaurant.model.dining.Table;
import com.restaurant.model.enums.TableStatus;

import java.nio.file.Path;

/** tables.txt: id;number;seats;status */
public class TableRepository extends TextFileRepository<Table> {

    public TableRepository(Path file) {
        super(file);
    }

    @Override
    protected String toLine(Table t) {
        return t.getId() + ";" + t.getNumber() + ";" + t.getSeats() + ";" + t.getStatus();
    }

    @Override
    protected Table fromLine(String[] f) {
        return new Table(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]), TableStatus.valueOf(f[3]));
    }
}
