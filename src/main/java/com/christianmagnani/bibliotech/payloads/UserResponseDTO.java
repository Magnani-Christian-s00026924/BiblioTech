package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.christianmagnani.bibliotech.enums.Role;

/**
 * Nota cosa NON c'e': la password. Nemmeno il suo hash.
 * Un DTO di risposta espone solo quello che il client puo' vedere.
 */
public record UserResponseDTO(UUID id,
                              String firstName,
                              String lastName,
                              String email,
                              Role role,
                              String avatarUrl,
                              LocalDate birthDate,
                              String phoneNumber,
                              LocalDateTime registeredAt,
                              boolean active) {
}
