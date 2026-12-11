package com.airtribe.meditrack.exception;

/** Thrown when an appointment id does not exist in the clinic. */
public class AppointmentNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** The id that was not found, null when it was not recorded. */
    private final String appointmentId;

    /**
     * Builds the exception for a missing appointment id.
     *
     * @param appointmentId the id that was looked up and not found
     */
    public AppointmentNotFoundException(String appointmentId) {
        super("No appointment found with id " + appointmentId);
        this.appointmentId = appointmentId;
    }

    /**
     * Builds the exception with a custom message and the underlying cause, which is
     * the chaining route used when a lookup fails inside another operation.
     *
     * @param message the message shown to the user
     * @param cause   the exception that caused this one
     */
    public AppointmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.appointmentId = null;
    }

    /** @return the appointment id that was not found, or null when it was not recorded */
    public String getAppointmentId() {
        return appointmentId;
    }
}
