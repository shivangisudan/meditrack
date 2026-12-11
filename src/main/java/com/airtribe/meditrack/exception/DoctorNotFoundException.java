package com.airtribe.meditrack.exception;

/** Thrown when a doctor id does not exist in the clinic. */
public class DoctorNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Builds the exception for a missing doctor id.
     *
     * @param doctorId the id that was looked up and not found
     */
    public DoctorNotFoundException(String doctorId) {
        super("No doctor found with id " + doctorId);
    }
}
