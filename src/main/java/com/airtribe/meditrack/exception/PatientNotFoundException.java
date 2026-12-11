package com.airtribe.meditrack.exception;

/** Thrown when a patient id does not exist in the clinic. */
public class PatientNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Builds the exception for a missing patient id.
     *
     * @param patientId the id that was looked up and not found
     */
    public PatientNotFoundException(String patientId) {
        super("No patient found with id " + patientId);
    }
}
