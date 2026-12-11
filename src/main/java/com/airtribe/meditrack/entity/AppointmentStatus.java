package com.airtribe.meditrack.entity;

/**
 * Lifecycle states of an {@link Appointment} and the transitions allowed between
 * them. Keeping the rules on the enum means no service can move an appointment
 * into an impossible state.
 */
public enum AppointmentStatus {

    /** Booked but not yet confirmed by the clinic. */
    PENDING,
    /** Confirmed and waiting for the visit. */
    CONFIRMED,
    /** The visit happened. */
    COMPLETED,
    /** Cancelled before the visit. */
    CANCELLED,
    /** The patient did not turn up. */
    NO_SHOW;

    /**
     * Says whether this status may move to {@code next}.
     *
     * @param next the status being moved to
     * @return true when the transition is allowed
     */
    public boolean canTransitionTo(AppointmentStatus next) {
        if (next == null || next == this) {
            return false;
        }
        switch (this) {
            case PENDING:
                return next == CONFIRMED || next == CANCELLED;
            case CONFIRMED:
                return next == COMPLETED || next == CANCELLED || next == NO_SHOW;
            case COMPLETED:
            case CANCELLED:
            case NO_SHOW:
                return false;
            default:
                return false;
        }
    }

    /**
     * Says whether this status is the end of the appointment's life.
     *
     * @return true for {@code COMPLETED}, {@code CANCELLED} and {@code NO_SHOW}
     */
    public boolean isFinal() {
        return this == COMPLETED || this == CANCELLED || this == NO_SHOW;
    }
}
