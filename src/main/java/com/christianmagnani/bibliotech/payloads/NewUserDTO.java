package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Payload di registrazione.
 * Non contiene role, active, registeredAt ne' avatarUrl: sono valori che decide
 * l'applicazione. Se role fosse qui, chiunque potrebbe registrarsi come ADMIN.
 */
public record NewUserDTO(

        @NotBlank(message = "Il nome è obbligatorio")
        @Size(min = 2, max = 50, message = "Il nome deve essere tra 2 e 50 caratteri")
        String firstName,

        @NotBlank(message = "Il cognome è obbligatorio")
        @Size(min = 2, max = 50, message = "Il cognome deve essere tra 2 e 50 caratteri")
        String lastName,

        @NotBlank(message = "L'email è obbligatoria")
        @Email(message = "L'email non è valida")
        @Size(max = 100, message = "L'email non può superare i 100 caratteri")
        String email,

        @NotBlank(message = "La password è obbligatoria")
        @Size(min = 8, max = 100, message = "La password deve avere almeno 8 caratteri")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
                 message = "La password deve contenere almeno una lettera e almeno un numero")
        String password,

        @Past(message = "La data di nascita deve essere nel passato")
        LocalDate birthDate,

        @Size(max = 30, message = "Il telefono non può superare i 30 caratteri")
        String phoneNumber
) {
}
