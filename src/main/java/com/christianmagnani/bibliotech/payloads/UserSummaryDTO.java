package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

/** Utente in versione ridotta, da annidare in prestiti, prenotazioni, recensioni. */
public record UserSummaryDTO(UUID id, String firstName, String lastName, String email) {
}
