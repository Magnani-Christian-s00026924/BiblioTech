package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

public record TopBorrowerDTO(UUID userId, String firstName, String lastName, String email, long loanCount) {
}
