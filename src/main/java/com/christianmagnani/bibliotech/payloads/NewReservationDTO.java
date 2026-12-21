package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

/** Non c'e' userId: si prenota per se' stessi, e chi sei lo dice il token. */
public record NewReservationDTO(

        @NotNull(message = "Il media è obbligatorio")
        UUID mediaId
) {
}
