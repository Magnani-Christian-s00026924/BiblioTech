package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

public record AuthorSummaryDTO(UUID id, String firstName, String lastName, String photoUrl) {
}
