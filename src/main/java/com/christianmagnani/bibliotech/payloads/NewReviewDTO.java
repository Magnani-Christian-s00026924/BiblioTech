package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Non c'e' userId: si recensisce in prima persona, e chi sei lo dice il token. */
public record NewReviewDTO(

        @NotNull(message = "Il media è obbligatorio")
        UUID mediaId,

        @NotNull(message = "Il voto è obbligatorio")
        @Min(value = 1, message = "Il voto minimo è 1")
        @Max(value = 5, message = "Il voto massimo è 5")
        Integer rating,

        @Size(max = 1000, message = "Il commento non può superare i 1000 caratteri")
        String comment
) {
}
