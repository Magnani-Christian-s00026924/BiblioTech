package com.christianmagnani.bibliotech.payloads;

public record CatalogueStatsDTO(long totalTitles, long books, long movies, long magazines, long availableTitles, long totalCopies) {
}
