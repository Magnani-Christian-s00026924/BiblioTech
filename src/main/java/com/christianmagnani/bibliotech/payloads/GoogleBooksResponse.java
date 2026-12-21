package com.christianmagnani.bibliotech.payloads;

import java.util.List;

/**
 * La forma della risposta di Google Books, ridotta ai soli campi che ci servono.
 * Jackson ignora tutti gli altri: non serve mappare l'intero JSON.
 */
public record GoogleBooksResponse(Integer totalItems, List<Item> items) {

    public record Item(VolumeInfo volumeInfo) {
    }

    public record VolumeInfo(String title,
                             String subtitle,
                             List<String> authors,
                             String publisher,
                             String publishedDate,
                             String description,
                             Integer pageCount,
                             String language,
                             ImageLinks imageLinks) {
    }

    public record ImageLinks(String smallThumbnail, String thumbnail) {
    }
}
