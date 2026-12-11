package com.airtribe.meditrack.exception;

/** Thrown when a patient id does not exist in the clinic. */
public class PatientNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PatientNotFoundException(String patientId) {
        super("No patient found with id " + patientId);
    }
}
