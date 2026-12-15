package com.restaurant.repository;

import com.restaurant.model.Identifiable;

import java.util.List;

/**
 * Where records are kept. Services only see this interface, so the storage behind it
 * can be replaced without touching them.
 */
public interface Repository<T extends Identifiable> {

    List<T> findAll();

    /** Returns null when there is no record with this id. */
    T findById(String id);

    /** Adds the item, or replaces the one with the same id. */
    void save(T item);

    void delete(String id);

    /** The next free id with this prefix: "O" + (highest number used + 1), e.g. "O7". */
    String nextId(String prefix);
}
