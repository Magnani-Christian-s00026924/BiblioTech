package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

import com.christianmagnani.bibliotech.enums.ContributionRole;

public record ContributionResponseDTO(UUID id,
                                      AuthorSummaryDTO author,
                                      ContributionRole role,
                                      Integer displayOrder) {
}
