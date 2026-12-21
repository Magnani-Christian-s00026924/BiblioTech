package com.christianmagnani.bibliotech.payloads;

import java.util.List;

/**
 * Forma della risposta di Open Library, ridotta ai campi utili.
 * La risposta completa e' una mappa con chiave dinamica "ISBN:9788807900228",
 * per questo il service la riceve come Map<String, OpenLibraryBook>.
 */
public record OpenLibraryBook(String title,
                              List<Named> authors,
                              List<Named> publishers,
                              String publish_date,
                              Integer number_of_pages,
                              Cover cover,
                              List<Named> subjects) {

    public record Named(String name) {
    }

    public record Cover(String small, String medium, String large) {
    }
}
