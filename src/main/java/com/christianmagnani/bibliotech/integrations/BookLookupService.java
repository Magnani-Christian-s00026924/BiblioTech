package com.christianmagnani.bibliotech.integrations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.BookLookupDTO;

/**
 * Coordina le due fonti bibliografiche.
 * Prova prima Google Books; se non risponde o non conosce l'ISBN, ripiega su
 * Open Library. Il resto dell'applicazione chiama solo questo service e non
 * sa quante fonti ci siano dietro.
 */
@Service
public class BookLookupService {

    private static final Logger log = LoggerFactory.getLogger(BookLookupService.class);

    private final GoogleBooksService googleBooks;
    private final OpenLibraryService openLibrary;

    public BookLookupService(GoogleBooksService googleBooks, OpenLibraryService openLibrary) {
        this.googleBooks = googleBooks;
        this.openLibrary = openLibrary;
    }

    public BookLookupDTO findByIsbn(String isbn) {
        try {
            return googleBooks.findByIsbn(isbn);
        } catch (Exception primoErrore) {
            log.warn("Google Books non utilizzabile per ISBN {} ({}): passo a Open Library",
                    isbn, primoErrore.getMessage());
            try {
                return openLibrary.findByIsbn(isbn);
            } catch (Exception secondoErrore) {
                // entrambe le fonti hanno fallito: se almeno una diceva "non trovato",
                // il problema e' l'ISBN, non il servizio
                if (primoErrore instanceof NotFoundException
                        || secondoErrore instanceof NotFoundException)
                    throw new NotFoundException(
                            "Nessun libro trovato con ISBN " + isbn
                            + " né su Google Books né su Open Library");
                throw secondoErrore;
            }
        }
    }
}
