package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Identifiable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic in-memory store keyed by id.
 *
 * <p>Backed by a {@link LinkedHashMap} so iteration keeps insertion order. Every
 * method is {@code synchronized}, which is the clinic's synchronisation
 * example: the console thread and a reminder thread can read the store without
 * seeing a half-updated map. It implements {@link Iterable} through its own
 * {@link Iterator}, so {@code for (Patient p : patients)} works.</p>
 *
 * @param <T> stored type, which must expose an id
 */
public class DataStore<T extends Identifiable> implements Iterable<T> {

    private final Map<String, T> items = new LinkedHashMap<>();

    public synchronized void add(T item) {
        if (item == null) {
            throw new InvalidDataException("Cannot store a null entity", null, "entity");
        }
        if (items.containsKey(item.getId())) {
            throw new InvalidDataException("Duplicate id: " + item.getId(), null, "id");
        }
        items.put(item.getId(), item);
    }

    /** Adds or replaces an entry; used when loading persisted data. */
    public synchronized void put(T item) {
        if (item == null) {
            throw new InvalidDataException("Cannot store a null entity", null, "entity");
        }
        items.put(item.getId(), item);
    }

    public synchronized T get(String id) {
        return items.get(id);
    }

    public synchronized Optional<T> find(String id) {
        return Optional.ofNullable(items.get(id));
    }

    public synchronized boolean contains(String id) {
        return items.containsKey(id);
    }

    public synchronized T remove(String id) {
        return items.remove(id);
    }

    public synchronized int size() {
        return items.size();
    }

    public synchronized void clear() {
        items.clear();
    }

    /** Snapshot of every stored item, safe to iterate outside the lock. */
    public synchronized List<T> all() {
        return new ArrayList<>(items.values());
    }

    public synchronized List<T> filter(Predicate<T> predicate) {
        List<T> matches = new ArrayList<>();
        for (T item : items.values()) {
            if (predicate.test(item)) {
                matches.add(item);
            }
        }
        return matches;
    }

    @Override
    public synchronized Iterator<T> iterator() {
        return new ArrayList<>(items.values()).iterator();
    }
}
