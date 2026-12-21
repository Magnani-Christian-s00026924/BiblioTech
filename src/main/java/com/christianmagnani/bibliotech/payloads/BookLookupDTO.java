package com.christianmagnani.bibliotech.payloads;

import java.util.List;

/** Risultato normalizzato della ricerca per ISBN: la nostra forma, non quella di Google. */
public record BookLookupDTO(String isbn,
                            String title,
                            List<String> authors,
                            String publisher,
                            Integer publicationYear,
                            String description,
                            Integer pageCount,
                            String language,
                            String coverUrl,
                            String source) {
}
