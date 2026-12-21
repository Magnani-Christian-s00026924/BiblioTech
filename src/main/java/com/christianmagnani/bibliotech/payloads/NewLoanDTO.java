package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record NewLoanDTO(

        @NotNull(message = "L'utente è obbligatorio")
        UUID userId,

        @NotNull(message = "Il media è obbligatorio")
        UUID mediaId
) {
}
