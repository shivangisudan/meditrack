package com.airtribe.meditrack.exception;

/** Wraps any I/O failure while loading or saving clinic data. */
public class PersistenceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Builds the exception for a failed read or write, keeping the cause.
     *
     * @param message what failed
     * @param cause   the underlying I/O exception
     */
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
