package com.airtribe.meditrack.exception;

import java.time.LocalDateTime;

/** Thrown when a requested appointment slot is already taken or outside clinic hours. */
public class SlotUnavailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** The slot that was already taken. */
    private final LocalDateTime slot;

    /**
     * Builds the exception for a slot that is already booked.
     *
     * @param slot   the slot that was requested
     * @param reason the message shown to the user
     */
    public SlotUnavailableException(LocalDateTime slot, String reason) {
        super("Slot " + slot + " is not available: " + reason);
        this.slot = slot;
    }

    /** @return the slot that was already taken */
    public LocalDateTime getSlot() {
        return slot;
    }
}
