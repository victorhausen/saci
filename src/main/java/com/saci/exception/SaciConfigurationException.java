package com.saci.exception;

/**
 * Thrown when there is an error in the configuration of the Saci client.
 */
public class SaciConfigurationException extends Exception {

    public SaciConfigurationException(String message) {
        super(message);
    }

    public SaciConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
