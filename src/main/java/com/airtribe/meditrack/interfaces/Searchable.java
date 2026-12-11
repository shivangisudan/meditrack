package com.airtribe.meditrack.interfaces;

import java.util.List;
import java.util.function.Predicate;

/**
 * Generic search contract used by the clinic services.
 *
 * @param <T> the type being searched
 */
public interface Searchable<T> {

    List<T> search(Predicate<T> criteria);

    default List<T> searchAll() {
        return search(item -> true);
    }

    default boolean isEmpty() {
        return searchAll().isEmpty();
    }
}
