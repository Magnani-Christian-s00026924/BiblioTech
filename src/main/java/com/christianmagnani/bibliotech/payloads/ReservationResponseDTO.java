package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDateTime;
import java.util.UUID;

import com.christianmagnani.bibliotech.enums.ReservationStatus;

public record ReservationResponseDTO(UUID id,
                                     UserSummaryDTO user,
                                     MediaBriefDTO media,
                                     LocalDateTime reservedAt,
                                     LocalDateTime expiresAt,
                                     ReservationStatus status,
                                     Integer queuePosition) {
}
