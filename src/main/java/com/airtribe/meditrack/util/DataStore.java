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

    /**
     * Stores an entity under its own id.
     *
     * @param item the entity to store
     */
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
    /**
     * Stores an entity, replacing any entity with the same id.
     *
     * @param item the entity to store
     */
    public synchronized void put(T item) {
        if (item == null) {
            throw new InvalidDataException("Cannot store a null entity", null, "entity");
        }
        items.put(item.getId(), item);
    }

    /**
     * Returns the entity with this id, or null when there is none.
     *
     * @param id the entity id
     * @return the entity or null
     */
    public synchronized T get(String id) {
        return items.get(id);
    }

    /**
     * Looks an entity up without throwing.
     *
     * @param id the entity id
     * @return the entity, empty when it is not stored
     */
    public synchronized Optional<T> find(String id) {
        return Optional.ofNullable(items.get(id));
    }

    /**
     * Says whether an entity with this id is stored.
     *
     * @param id the entity id
     * @return true when it is stored
     */
    public synchronized boolean contains(String id) {
        return items.containsKey(id);
    }

    /**
     * Removes an entity.
     *
     * @param id the entity id
     * @return the removed entity, or null when there was none
     */
    public synchronized T remove(String id) {
        return items.remove(id);
    }

    /** @return how many entities are stored */
    public synchronized int size() {
        return items.size();
    }

    /** Removes every entity, used when loading a saved session. */
    public synchronized void clear() {
        items.clear();
    }

    /** Snapshot of every stored item, safe to iterate outside the lock. */
    /**
     * Every stored entity, in insertion order.
     *
     * @return a copy of the stored entities
     */
    public synchronized List<T> all() {
        return new ArrayList<>(items.values());
    }

    /**
     * Entities that match a condition.
     *
     * @param predicate the condition to match
     * @return the matching entities, in insertion order
     */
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
