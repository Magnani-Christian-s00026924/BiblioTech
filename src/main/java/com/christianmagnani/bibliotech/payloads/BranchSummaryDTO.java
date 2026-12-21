package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

/**
 * Versione ridotta di Branch, da annidare dentro altre risposte.
 * Nella scheda di un media servono il nome e la città della sede,
 * non orari, telefono e indirizzo completo.
 */
public record BranchSummaryDTO(UUID id, String name, String city) {
}
