package com.airtribe.meditrack.exception;

/**
 * Thrown when user input or persisted data fails validation.
 *
 * <p>Carries the offending field name so the console can point at the exact
 * input, and supports exception chaining for wrapped parse failures.</p>
 */
public class InvalidDataException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** The field that failed validation, when it is known. */
    private final String field;

    /**
     * Builds the exception without a cause or field name.
     *
     * @param message what was wrong
     */
    public InvalidDataException(String message) {
        this(message, null, null);
    }

    /**
     * Builds the exception keeping the underlying cause, which is the chaining route.
     *
     * @param message what was wrong
     * @param cause   the exception that caused this one
     */
    public InvalidDataException(String message, Throwable cause) {
        this(message, cause, null);
    }

    /**
     * Builds the exception naming the field that failed, which is what the console prints.
     *
     * @param message what was wrong
     * @param cause   the exception that caused this one, may be null
     * @param field   the field that failed validation
     */
    public InvalidDataException(String message, Throwable cause, String field) {
        super(message, cause);
        this.field = field;
    }

    /** @return the field that failed validation, or null */
    public String getField() {
        return field;
    }
}
