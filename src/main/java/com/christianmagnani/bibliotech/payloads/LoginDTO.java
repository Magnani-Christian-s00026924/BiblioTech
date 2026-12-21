package com.christianmagnani.bibliotech.payloads;

import jakarta.validation.constraints.NotBlank;

public record LoginDTO(

        @NotBlank(message = "L'email è obbligatoria")
        String email,

        @NotBlank(message = "La password è obbligatoria")
        String password
) {
}
