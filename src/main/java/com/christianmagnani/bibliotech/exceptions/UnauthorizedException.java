package com.christianmagnani.bibliotech.exceptions;

/** Credenziali mancanti, errate o token non valido: HTTP 401. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
