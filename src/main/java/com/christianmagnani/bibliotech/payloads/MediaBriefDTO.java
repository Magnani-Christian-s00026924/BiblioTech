package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

/** Media in versione minima: in un prestito servono tipo e titolo, non la scheda. */
public record MediaBriefDTO(UUID id, String type, String title) {
}
