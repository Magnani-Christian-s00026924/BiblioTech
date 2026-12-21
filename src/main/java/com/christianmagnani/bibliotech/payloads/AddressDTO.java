package com.christianmagnani.bibliotech.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressDTO(

        @NotBlank(message = "La via è obbligatoria")
        @Size(max = 120, message = "La via non può superare i 120 caratteri")
        String street,

        @NotBlank(message = "La città è obbligatoria")
        @Size(max = 60, message = "La città non può superare i 60 caratteri")
        String city,

        @NotBlank(message = "Il CAP è obbligatorio")
        @Pattern(regexp = "\\d{5}", message = "Il CAP deve essere di 5 cifre")
        String postalCode,

        @NotBlank(message = "La provincia è obbligatoria")
        @Pattern(regexp = "[A-Za-z]{2}", message = "La provincia deve essere di 2 lettere")
        String province
) {
}