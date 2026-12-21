package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

public record MostBorrowedDTO(UUID mediaId, String title, long loanCount) {
}
