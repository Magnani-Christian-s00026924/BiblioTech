package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

/** Cosa un utente puo' cambiare di se'. Non ci sono email, password, ruolo ne' stato. */
public record UpdateProfileDTO(

        @NotBlank(message = "Il nome è obbligatorio")
        @Size(min = 2, max = 50) String firstName,

        @NotBlank(message = "Il cognome è obbligatorio")
        @Size(min = 2, max = 50) String lastName,

        @Past(message = "La data di nascita deve essere nel passato")
        LocalDate birthDate,

        @Size(max = 30) String phoneNumber
) {
}
