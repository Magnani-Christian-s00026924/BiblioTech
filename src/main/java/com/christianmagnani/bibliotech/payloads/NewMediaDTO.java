package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

/**
 * Campi comuni a tutti i media in ingresso.
 * I tre record che la implementano li dichiarano come propri componenti:
 * i metodi accessor generati dal record soddisfano l'interfaccia in automatico.
 */
public interface NewMediaDTO {

    String title();

    Integer publicationYear();

    String description();

    String language();

    int totalCopies();

    UUID categoryId();

    UUID branchId();
}
