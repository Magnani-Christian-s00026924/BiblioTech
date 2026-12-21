package com.christianmagnani.bibliotech.enums;

public enum ReservationStatus {
    PENDING,    // in coda, tutte le copie sono in prestito
    READY,      // una copia si è liberata: l'utente può ritirarla
    FULFILLED,  // ritirata, è diventata un prestito
    CANCELLED,  // annullata dall'utente
    EXPIRED     // non ritirata entro la scadenza
}