package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDateTime;
import java.util.UUID;

import com.christianmagnani.bibliotech.enums.MediaFormat;

public record MovieResponseDTO(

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

        // ---------- specifici del film ----------
        Integer durationMinutes,
        MediaFormat format,
        Integer minimumAge

) implements MediaResponseDTO {
}
