package com.christianmagnani.bibliotech.enums;

public enum Role {
    MEMBER,      // utente iscritto: prende in prestito, prenota, recensisce
    LIBRARIAN,   // bibliotecario: gestisce catalogo, prestiti, sanzioni
    ADMIN        // amministratore: gestisce utenti, sedi, bibliotecari
}