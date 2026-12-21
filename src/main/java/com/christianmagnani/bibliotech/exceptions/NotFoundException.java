package com.christianmagnani.bibliotech.exceptions;

import java.util.UUID;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(UUID id) {
        super("Il record con id " + id + " non è stato trovato");
    }
}