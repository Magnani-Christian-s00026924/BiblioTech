package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDate;
import java.util.UUID;

import com.christianmagnani.bibliotech.enums.LoanStatus;

public record LoanResponseDTO(UUID id,
                              UserSummaryDTO user,
                              MediaBriefDTO media,
                              UserSummaryDTO processedBy,
                              LocalDate loanDate,
                              LocalDate dueDate,
                              LocalDate returnDate,
                              LoanStatus status,
                              int renewalCount,
                              boolean overdue,
                              long daysOverdue) {
}
