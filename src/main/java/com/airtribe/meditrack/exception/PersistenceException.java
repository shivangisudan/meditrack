package com.airtribe.meditrack.exception;

/** Wraps any I/O failure while loading or saving clinic data. */
public class PersistenceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
