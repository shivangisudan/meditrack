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
    public static IdGenerator eager() {
        return EAGER_INSTANCE;
    }

    /** Lazy Singleton instance, created on first call. */
    public static IdGenerator lazy() {
        return Holder.INSTANCE;
    }

    private static final class Holder {
        private static final IdGenerator INSTANCE = new IdGenerator();
    }

    public String nextId(EntityType type) {
        if (type == null) {
            throw new IllegalArgumentException("Entity type must not be null");
        }
        return type.getPrefix() + "-" + COUNTERS.get(type).incrementAndGet();
    }

    /** Used when loading persisted data so new ids continue after the stored ones. */
    public void ensureAbove(EntityType type, int value) {
        COUNTERS.get(type).updateAndGet(current -> Math.max(current, value));
    }

    /** Test hook: resets a counter. */
    public void reset(EntityType type, int start) {
        COUNTERS.get(type).set(start);
    }
}
