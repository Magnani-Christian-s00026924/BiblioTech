package com.christianmagnani.bibliotech.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordDTO(

        @NotBlank(message = "La password attuale è obbligatoria")
        String currentPassword,

        @NotBlank(message = "La nuova password è obbligatoria")
        @Size(min = 8, max = 100, message = "La password deve avere almeno 8 caratteri")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
                 message = "La password deve contenere almeno una lettera e almeno un numero")
        String newPassword
) {
}
