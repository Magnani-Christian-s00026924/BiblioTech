package com.christianmagnani.bibliotech.payloads;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.christianmagnani.bibliotech.enums.FineStatus;

public record FineResponseDTO(UUID id,
                              UUID loanId,
                              UserSummaryDTO user,
                              MediaBriefDTO media,
                              LocalDate dueDate,
                              LocalDate returnDate,
                              BigDecimal amount,
                              FineStatus status,
                              LocalDateTime issuedAt,
                              LocalDateTime paidAt,
                              String notes) {
}
