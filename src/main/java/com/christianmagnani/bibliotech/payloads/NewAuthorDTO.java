package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record NewAuthorDTO(

        @NotBlank(message = "Il nome è obbligatorio")
        @Size(min = 2, max = 60, message = "Il nome deve essere tra 2 e 60 caratteri")
        String firstName,

        @NotBlank(message = "Il cognome è obbligatorio")
        @Size(min = 2, max = 60, message = "Il cognome deve essere tra 2 e 60 caratteri")
        String lastName,

        @Size(max = 1000, message = "La biografia non può superare i 1000 caratteri")
        String biography,

        @Past(message = "La data di nascita deve essere nel passato")
        LocalDate birthDate,

        @Past(message = "La data di morte deve essere nel passato")
        LocalDate deathDate,

        @Size(max = 60, message = "La nazionalità non può superare i 60 caratteri")
        String nationality
) {
}
