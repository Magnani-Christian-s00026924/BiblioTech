package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDateTime;
import java.util.UUID;

import com.christianmagnani.bibliotech.enums.Periodicity;

public record MagazineResponseDTO(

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

        // ---------- specifici della rivista ----------
        String issn,
        Integer issueNumber,
        Periodicity periodicity

) implements MediaResponseDTO {
}
