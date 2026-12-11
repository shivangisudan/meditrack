package com.airtribe.meditrack.util;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe id generator implemented as a Singleton, shown in both flavours.
 *
 * <ul>
 *   <li>{@link #eager()} - eager initialisation, the instance is built when the
 *       class is loaded.</li>
 *   <li>{@link #lazy()} - lazy initialisation with the holder idiom, the instance
 *       is built on first use and the JVM guarantees it is built once.</li>
 * </ul>
 *
 * <p>Counters are {@link AtomicInteger}s, so ids stay unique when several
 * threads create appointments at the same time.</p>
 */
public final class IdGenerator {

    private static final IdGenerator EAGER_INSTANCE = new IdGenerator();

    private static final Map<EntityType, AtomicInteger> COUNTERS = new EnumMap<>(EntityType.class);

    static {
        for (EntityType type : EntityType.values()) {
            COUNTERS.put(type, new AtomicInteger(1000));
        }
    }

    private IdGenerator() {
        // Singleton: no public constructor
    }

    /** Eager Singleton instance. */
    /**
     * The eagerly created instance: the holder is built when the class loads.
     *
     * @return the shared generator
     */
    public static IdGenerator eager() {
        return EAGER_INSTANCE;
    }

    /** Lazy Singleton instance, created on first call. */
    /**
     * The lazily created instance: the holder class is only initialised on the first call.
     *
     * @return the shared generator
     */
    public static IdGenerator lazy() {
        return Holder.INSTANCE;
    }

    private static final class Holder {
        private static final IdGenerator INSTANCE = new IdGenerator();
    }

    /**
     * Returns the next id for one entity type, e.g. {@code DOC-1004}.
     *
     * @param type the kind of entity that needs an id
     * @return the next id, unique within this run
     */
    public String nextId(EntityType type) {
        if (type == null) {
            throw new IllegalArgumentException("Entity type must not be null");
        }
        return type.getPrefix() + "-" + COUNTERS.get(type).incrementAndGet();
    }

    /** Used when loading persisted data so new ids continue after the stored ones. */
    /**
     * Raises a counter so ids loaded from disk are never handed out twice.
     *
     * @param type  the kind of entity
     * @param value the highest number already used
     */
    public void ensureAbove(EntityType type, int value) {
        COUNTERS.get(type).updateAndGet(current -> Math.max(current, value));
    }

    /** Test hook: resets a counter. */
    /**
     * Puts a counter back to a known value, used by the tests.
     *
     * @param type  the kind of entity
     * @param start the value the next id is built from
     */
    public void reset(EntityType type, int start) {
        COUNTERS.get(type).set(start);
    }
}
