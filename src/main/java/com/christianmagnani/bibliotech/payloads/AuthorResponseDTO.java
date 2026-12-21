package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDate;
import java.util.UUID;

public record AuthorResponseDTO(UUID id, String firstName, String lastName,
                                String biography, LocalDate birthDate,
                                LocalDate deathDate, String nationality,
                                String photoUrl) {
}
