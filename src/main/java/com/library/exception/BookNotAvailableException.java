package com.library.exception;

/**
 * Thrown when a requested book or copy is not available for borrowing or reservation.
 */
public class BookNotAvailableException extends RuntimeException {

    public BookNotAvailableException(String message) {
        super(message);
    }

    public BookNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
