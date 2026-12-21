package com.christianmagnani.bibliotech.integrations;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.christianmagnani.bibliotech.exceptions.ExternalServiceException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.BookLookupDTO;
import com.christianmagnani.bibliotech.payloads.OpenLibraryBook;

/**
 * Seconda fonte bibliografica: Open Library (Internet Archive).
 * Nessuna chiave e nessuna quota per IP, a differenza di Google Books.
 */
@Service
public class OpenLibraryService {

    private static final Pattern ANNO = Pattern.compile("(\\d{4})");

    private final RestClient openLibraryClient;

    public OpenLibraryService(RestClient openLibraryClient) {
        this.openLibraryClient = openLibraryClient;
    }

    public BookLookupDTO findByIsbn(String isbn) {
        String isbnPulito = isbn.replaceAll("[^0-9Xx]", "");
        String chiave = "ISBN:" + isbnPulito;

        Map<String, OpenLibraryBook> risposta;
        try {
            risposta = openLibraryClient.get()
                    .uri(uri -> uri.path("/api/books")
                                   .queryParam("bibkeys", chiave)
                                   .queryParam("format", "json")
                                   .queryParam("jscmd", "data")
                                   .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, OpenLibraryBook>>() {});
        } catch (Exception ex) {
            throw new ExternalServiceException("Open Library non è raggiungibile", ex);
        }

        if (risposta == null || !risposta.containsKey(chiave))
            throw new NotFoundException("Nessun libro trovato su Open Library con ISBN " + isbn);

        OpenLibraryBook libro = risposta.get(chiave);

        return new BookLookupDTO(
                isbnPulito,
                tronca(libro.title(), 200),
                nomi(libro.authors()),
                libro.publishers() == null || libro.publishers().isEmpty()
                        ? null : libro.publishers().get(0).name(),
                estraiAnno(libro.publish_date()),
                descrizioneDaArgomenti(libro.subjects()),
                libro.number_of_pages(),
                null,                                     // Open Library non espone la lingua
                libro.cover() == null ? null : libro.cover().medium(),
                "Open Library");
    }

    private List<String> nomi(List<OpenLibraryBook.Named> lista) {
        return lista == null ? List.of() : lista.stream().map(OpenLibraryBook.Named::name).toList();
    }

    /** publish_date puo' essere "2006" oppure "Jun 05, 2013": cerchiamo 4 cifre. */
    private Integer estraiAnno(String data) {
        if (data == null) return null;
        Matcher m = ANNO.matcher(data);
        return m.find() ? Integer.parseInt(m.group(1)) : null;
    }

    /** Open Library non ha un abstract, ma ha gli argomenti: meglio di niente. */
    private String descrizioneDaArgomenti(List<OpenLibraryBook.Named> subjects) {
        if (subjects == null || subjects.isEmpty()) return null;
        String elenco = subjects.stream().limit(8)
                .map(OpenLibraryBook.Named::name)
                .reduce((a, b) -> a + ", " + b).orElse("");
        return tronca("Argomenti: " + elenco, 2000);
    }

    private String tronca(String testo, int max) {
        if (testo == null) return null;
        return testo.length() <= max ? testo : testo.substring(0, max - 3) + "...";
    }
}
