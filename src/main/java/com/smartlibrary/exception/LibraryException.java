package com.smartlibrary.exception;

/**
 * Custom exception class for handling library-specific errors
 * such as invalid login, out-of-stock books, or duplicate registrations.
 * Demonstrates Exception Handling in Java.
 */
public class LibraryException extends Exception {

    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
