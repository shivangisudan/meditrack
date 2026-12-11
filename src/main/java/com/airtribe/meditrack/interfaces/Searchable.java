package com.airtribe.meditrack.interfaces;

import java.util.List;
import java.util.function.Predicate;

/**
 * Generic search contract used by the clinic services.
 *
 * @param <T> the type being searched
 */
public interface Searchable<T> {

    /**
     * Finds the records that match a condition.
     *
     * @param criteria the condition to match
     * @return the matching records
     */
    List<T> search(Predicate<T> criteria);

    /**
     * Every record, using the default method so each service gets it for free.
     *
     * @return all records
     */
    default List<T> searchAll() {
        return search(item -> true);
    }

    /**
     * Says whether there is nothing to search.
     *
     * @return true when there are no records
     */
    default boolean isEmpty() {
        return searchAll().isEmpty();
    }
}
