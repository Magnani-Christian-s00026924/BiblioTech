package com.christianmagnani.bibliotech.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewCategoryDTO(

        @NotBlank(message = "Il nome della categoria è obbligatorio")
        @Size(min = 2, max = 60, message = "Il nome deve essere tra 2 e 60 caratteri")
        String name,

        @Size(max = 300, message = "La descrizione non può superare i 300 caratteri")
        String description
) {
}