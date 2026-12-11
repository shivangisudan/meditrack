package com.airtribe.meditrack.exception;

/** Thrown when a doctor id does not exist in the clinic. */
public class DoctorNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DoctorNotFoundException(String doctorId) {
        super("No doctor found with id " + doctorId);
    }
}
