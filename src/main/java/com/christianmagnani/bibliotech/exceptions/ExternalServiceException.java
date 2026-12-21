package com.christianmagnani.bibliotech.exceptions;

/** Un servizio esterno non risponde o risponde male: HTTP 502. Non e' colpa nostra. */
public class ExternalServiceException extends RuntimeException {

    public ExternalServiceException(String message) {
        super(message);
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
