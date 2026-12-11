package com.airtribe.meditrack.exception;

/**
 * Thrown when user input or persisted data fails validation.
 *
 * <p>Carries the offending field name so the console can point at the exact
 * input, and supports exception chaining for wrapped parse failures.</p>
 */
public class InvalidDataException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String field;

    public InvalidDataException(String message) {
        this(message, null, null);
    }

    public InvalidDataException(String message, Throwable cause) {
        this(message, cause, null);
    }

    public InvalidDataException(String message, Throwable cause, String field) {
        super(message, cause);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
