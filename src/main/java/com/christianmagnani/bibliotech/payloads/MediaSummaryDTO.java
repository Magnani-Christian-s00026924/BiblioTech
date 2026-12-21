package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

/**
 * Riga del catalogo. Usata nelle liste paginate, dove libri, film e riviste
 * compaiono mescolati: contiene solo i campi comuni, piu' il discriminatore
 * "type" che dice al client di che sottotipo si tratta.
 */
public record MediaSummaryDTO(UUID id,
                              String type,
                              String title,
                              Integer publicationYear,
                              String coverUrl,
                              String categoryName,
                              String branchName,
                              int totalCopies,
                              int availableCopies,
                              boolean available) {
}
