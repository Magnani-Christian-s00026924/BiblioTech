package com.christianmagnani.bibliotech.exceptions;

/** Autenticato ma senza i permessi per questa operazione: HTTP 403. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
