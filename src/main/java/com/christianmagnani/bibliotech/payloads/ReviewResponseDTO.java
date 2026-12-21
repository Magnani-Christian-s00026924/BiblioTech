package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReviewResponseDTO(UUID id,
                                UserSummaryDTO user,
                                MediaBriefDTO media,
                                int rating,
                                String comment,
                                LocalDateTime createdAt,
                                LocalDateTime updatedAt) {
}
