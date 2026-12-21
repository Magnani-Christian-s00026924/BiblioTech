package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

/**
 * Contratto comune alle risposte di dettaglio dei tre sottotipi di media.
 * Serve al controller come tipo di ritorno di GET /media/{id}: il metodo
 * dichiara MediaResponseDTO e restituisce il record concreto che serve.
 */
public interface MediaResponseDTO {

    UUID id();

    String type();

    String title();
}
