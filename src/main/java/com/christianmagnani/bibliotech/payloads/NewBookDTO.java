package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NewBookDTO(

        // ---------- campi comuni a tutti i media ----------

        @NotBlank(message = "Il titolo è obbligatorio")
        @Size(min = 1, max = 200, message = "Il titolo non può superare i 200 caratteri")
        String title,

        @Min(value = 1450, message = "L'anno di pubblicazione non è plausibile")
        Integer publicationYear,

        @Size(max = 2000, message = "La descrizione non può superare i 2000 caratteri")
        String description,

        @Size(max = 40, message = "La lingua non può superare i 40 caratteri")
        String language,

        @Min(value = 1, message = "Devi indicare almeno una copia")
        int totalCopies,

        @NotNull(message = "La categoria è obbligatoria")
        UUID categoryId,

        @NotNull(message = "La sede è obbligatoria")
        UUID branchId,

        // ---------- campi specifici del libro ----------

        @NotBlank(message = "L'ISBN è obbligatorio")
        @Pattern(regexp = "[0-9-]{10,17}",
                 message = "L'ISBN può contenere solo cifre e trattini, da 10 a 17 caratteri")
        String isbn,

        @Positive(message = "Il numero di pagine deve essere positivo")
        Integer pageCount,

        @Size(max = 100, message = "L'editore non può superare i 100 caratteri")
        String publisher

) implements NewMediaDTO {
}
