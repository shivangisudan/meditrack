package com.airtribe.meditrack.exception;

/** Thrown when an appointment id does not exist in the clinic. */
public class AppointmentNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String appointmentId;

    public AppointmentNotFoundException(String appointmentId) {
        super("No appointment found with id " + appointmentId);
        this.appointmentId = appointmentId;
    }

    public AppointmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.appointmentId = null;
    }

    public String getAppointmentId() {
        return appointmentId;
    }
}
