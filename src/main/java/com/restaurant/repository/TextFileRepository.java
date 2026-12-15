package com.restaurant.repository;

import com.restaurant.model.Identifiable;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Keeps every record of one text file in memory and rewrites the whole file on each change.
 * One line = one record, fields separated by ';'. Subclasses only say how one record becomes
 * a line (toLine) and back (fromLine): the template method pattern.
 */
public abstract class TextFileRepository<T extends Identifiable> implements Repository<T> {

    private final Path file;
    private final Map<String, T> items = new LinkedHashMap<>();

    protected TextFileRepository(Path file) {
        this.file = file;
        load();
    }

    protected abstract String toLine(T item);

    /** f = the line split at ';'. Throwing any RuntimeException marks the line as bad. */
    protected abstract T fromLine(String[] f);

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public T findById(String id) {
        return items.get(id);
    }

    @Override
    public void save(T item) {
        items.put(item.getId(), item);
        writeAll();
    }

    @Override
    public void delete(String id) {
        items.remove(id);
        writeAll();
    }

    @Override
    public String nextId(String prefix) {
        int highest = 0;
        for (String id : items.keySet()) {
            if (id.startsWith(prefix)) {
                try {
                    int number = Integer.parseInt(id.substring(prefix.length()));
                    if (number > highest) {
                        highest = number;
                    }
                } catch (NumberFormatException e) {
                }
            }
        }
        return prefix + (highest + 1);
    }

    /** User text must not contain our separators, or it would break the file. Returns it trimmed. */
    public static String checkText(String s) {
        if (s.contains(";") || s.contains("|") || s.contains("#") || s.contains("\n") || s.contains("\r")) {
            throw new IllegalArgumentException("Text cannot contain ; | # or line breaks");
        }
        return s.trim();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        Scanner in = null;
        try {
            in = new Scanner(file.toFile(), StandardCharsets.UTF_8);
            while (in.hasNextLine()) {
                String line = in.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                try {
                    T item = fromLine(line.split(";", -1));
                    items.put(item.getId(), item);
                } catch (RuntimeException e) {
                    System.err.println("Skipped bad line in " + file + ": " + line);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + file);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }

    private void writeAll() {
        StringBuilder text = new StringBuilder();
        for (T item : items.values()) {
            text.append(toLine(item)).append(System.lineSeparator());
        }
        FileWriter out = null;
        try {
            out = new FileWriter(file.toFile(), StandardCharsets.UTF_8);
            out.write(text.toString());
        } catch (IOException e) {
            throw new IllegalStateException("Could not save " + file);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    throw new IllegalStateException("Could not save " + file);
                }
            }
        }
    }
}
