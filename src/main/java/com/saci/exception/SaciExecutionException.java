package com.saci.exception;

/**
 * Thrown when an error occurs during the execution of a SaciAction.
 */
public class SaciExecutionException extends Exception {

    public SaciExecutionException(String message) {
        super(message);
    }

    public SaciExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
