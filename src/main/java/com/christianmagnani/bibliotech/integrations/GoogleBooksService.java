package com.christianmagnani.bibliotech.integrations;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.christianmagnani.bibliotech.exceptions.ExternalServiceException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.BookLookupDTO;
import com.christianmagnani.bibliotech.payloads.GoogleBooksResponse;

/**
 * Integrazione con l'API pubblica di Google Books.
 * Dato un ISBN restituisce i dati bibliografici gia' normalizzati nel nostro formato,
 * cosi' il resto dell'applicazione non sa nemmeno che esista Google.
 */
@Service
public class GoogleBooksService {

    private final RestClient googleBooksClient;

    public GoogleBooksService(RestClient googleBooksClient) {
        this.googleBooksClient = googleBooksClient;
    }

    public BookLookupDTO findByIsbn(String isbn) {
        String isbnPulito = isbn.replaceAll("[^0-9Xx]", "");

        GoogleBooksResponse risposta;
        try {
            risposta = googleBooksClient.get()
                    .uri(uri -> uri.path("/volumes").queryParam("q", "isbn:" + isbnPulito).build())
                    .retrieve()
                    .body(GoogleBooksResponse.class);
        } catch (Exception ex) {
            // rete assente, servizio giu', rate limit: non e' un errore del client
            throw new ExternalServiceException(
                    "Google Books non è raggiungibile in questo momento. Riprova più tardi "
                    + "oppure inserisci il libro manualmente", ex);
        }

        if (risposta == null || risposta.totalItems() == null || risposta.totalItems() == 0
                || risposta.items() == null || risposta.items().isEmpty())
            throw new NotFoundException("Nessun libro trovato su Google Books con ISBN " + isbn);

        GoogleBooksResponse.VolumeInfo info = risposta.items().get(0).volumeInfo();

        return new BookLookupDTO(
                isbnPulito,
                componiTitolo(info),
                info.authors() == null ? List.of() : info.authors(),
                info.publisher(),
                estraiAnno(info.publishedDate()),
                tronca(info.description(), 2000),
                info.pageCount(),
                info.language(),
                httpsSicuro(info.imageLinks() == null ? null : info.imageLinks().thumbnail()),
                "Google Books");
    }

    // ---------- normalizzazione ----------

    private String componiTitolo(GoogleBooksResponse.VolumeInfo info) {
        if (info.subtitle() == null || info.subtitle().isBlank()) return info.title();
        return tronca(info.title() + ". " + info.subtitle(), 200);
    }

    /** publishedDate puo' essere "1957", "1957-06" o "1957-06-12". */
    private Integer estraiAnno(String publishedDate) {
        if (publishedDate == null || publishedDate.length() < 4) return null;
        try {
            return Integer.parseInt(publishedDate.substring(0, 4));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String tronca(String testo, int max) {
        if (testo == null) return null;
        return testo.length() <= max ? testo : testo.substring(0, max - 3) + "...";
    }

    /** Google restituisce ancora link http://: un frontend in https li bloccherebbe. */
    private String httpsSicuro(String url) {
        if (url == null) return null;
        return url.startsWith("http://") ? url.replaceFirst("http://", "https://") : url;
    }
}
