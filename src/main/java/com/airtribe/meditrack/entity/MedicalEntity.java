package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Identifiable;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Root of the MediTrack entity hierarchy.
 *
 * <p>Every entity carries an immutable id and a creation timestamp, and must be
 * able to describe itself. The class is abstract so that
 * {@link #getSummary()} and {@link #compareTo(MedicalEntity)} are implemented by
 * the concrete types, which is where dynamic dispatch happens at runtime.</p>
 */
public abstract class MedicalEntity implements Identifiable, Comparable<MedicalEntity>, Serializable {

    private static final long serialVersionUID = 1L;

    /** The entity id, assigned once and never changed. */
    private final String id;
    /** When the entity was created. */
    private final LocalDateTime createdAt;

    /**
     * Creates an entity stamped with the current time.
     *
     * @param id the entity id, must not be empty
     */
    protected MedicalEntity(String id) {
        this(id, LocalDateTime.now());
    }

    /**
     * Creates an entity with an explicit creation time, used when restoring saved data.
     *
     * @param id        the entity id, must not be empty
     * @param createdAt when the entity was first created
     */
    protected MedicalEntity(String id, LocalDateTime createdAt) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Entity id must not be empty");
        }
        this.id = id.trim();
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    @Override
    public String getId() {
        return id;
    }

    /** @return when the entity was created */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * One-line human readable description, implemented per concrete entity.
     *
     * @return the description shown in lists and confirmations
     */
    public abstract String getSummary();

    /**
     * Natural ordering used by sorted views: entity type first, then id, so the
     * ordering is stable across runs.
     */
    @Override
    public int compareTo(MedicalEntity other) {
        int byType = getClass().getSimpleName().compareTo(other.getClass().getSimpleName());
        return byType != 0 ? byType : id.compareTo(other.getId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MedicalEntity that = (MedicalEntity) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass().getName(), id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id='" + id + "'}";
    }
}
