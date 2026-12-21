package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

import com.christianmagnani.bibliotech.enums.ContributionRole;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NewContributionDTO(

        @NotNull(message = "L'autore è obbligatorio")
        UUID authorId,

        @NotNull(message = "Il ruolo è obbligatorio")
        ContributionRole role,

        @Positive(message = "L'ordine di visualizzazione deve essere positivo")
        Integer displayOrder
) {
}
