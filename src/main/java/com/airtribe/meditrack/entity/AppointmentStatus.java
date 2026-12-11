package com.airtribe.meditrack.entity;

/**
 * Lifecycle states of an {@link Appointment} and the transitions allowed between
 * them. Keeping the rules on the enum means no service can move an appointment
 * into an impossible state.
 */
public enum AppointmentStatus {

    PENDING,
    CONFIRMED,
    COMPLETED,
    CANCELLED,
    NO_SHOW;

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

    public boolean isFinal() {
        return this == COMPLETED || this == CANCELLED || this == NO_SHOW;
    }
}
