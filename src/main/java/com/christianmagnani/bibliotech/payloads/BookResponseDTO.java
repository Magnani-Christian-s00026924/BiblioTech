package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookResponseDTO(

        // ---------- comuni ----------
        UUID id,
        String type,
        String title,
        Integer publicationYear,
        String description,
        String coverUrl,
        String language,
        int totalCopies,
        int availableCopies,
        LocalDateTime addedAt,
        CategoryResponseDTO category,
        BranchSummaryDTO branch,

        // ---------- specifici del libro ----------
        String isbn,
        Integer pageCount,
        String publisher

) implements MediaResponseDTO {
}
