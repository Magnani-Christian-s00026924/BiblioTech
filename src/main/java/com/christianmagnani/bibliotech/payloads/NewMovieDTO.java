package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

import com.christianmagnani.bibliotech.enums.MediaFormat;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NewMovieDTO(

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

        // ---------- campi specifici del film ----------

        @NotNull(message = "La durata è obbligatoria")
        @Positive(message = "La durata deve essere positiva")
        Integer durationMinutes,

        @NotNull(message = "Il formato è obbligatorio: DVD, BLU_RAY o VHS")
        MediaFormat format,

        @Min(value = 0, message = "L'età minima non può essere negativa")
        @Max(value = 21, message = "L'età minima non è plausibile")
        Integer minimumAge

) implements NewMediaDTO {
}
