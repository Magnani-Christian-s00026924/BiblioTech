package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

import com.christianmagnani.bibliotech.enums.Periodicity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NewMagazineDTO(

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

        // ---------- campi specifici della rivista ----------

        @Pattern(regexp = "[0-9]{4}-[0-9]{3}[0-9xX]",
                 message = "L'ISSN deve avere il formato 1234-567X")
        String issn,

        @NotNull(message = "Il numero di uscita è obbligatorio")
        @Positive(message = "Il numero di uscita deve essere positivo")
        Integer issueNumber,

        @NotNull(message = "La periodicità è obbligatoria")
        Periodicity periodicity

) implements NewMediaDTO {
}
