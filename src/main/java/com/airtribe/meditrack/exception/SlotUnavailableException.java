package com.airtribe.meditrack.exception;

import java.time.LocalDateTime;

/** Thrown when a requested appointment slot is already taken or outside clinic hours. */
public class SlotUnavailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final LocalDateTime slot;

    public SlotUnavailableException(LocalDateTime slot, String reason) {
        super("Slot " + slot + " is not available: " + reason);
        this.slot = slot;
    }

    public LocalDateTime getSlot() {
        return slot;
    }
}
