package com.christianmagnani.bibliotech.payloads;

import java.time.LocalTime;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NewBranchDTO(

        @NotBlank(message = "Il nome della sede è obbligatorio")
        @Size(min = 3, max = 80, message = "Il nome deve essere tra 3 e 80 caratteri")
        String name,

        @NotNull(message = "L'indirizzo è obbligatorio")
        @Valid
        AddressDTO address,

        @Size(max = 30, message = "Il telefono non può superare i 30 caratteri")
        String phoneNumber,

        @Email(message = "L'email non è valida")
        @Size(max = 100)
        String email,

        @NotNull(message = "L'orario di apertura è obbligatorio")
        LocalTime openingTime,

        @NotNull(message = "L'orario di chiusura è obbligatorio")
        LocalTime closingTime
) {
}