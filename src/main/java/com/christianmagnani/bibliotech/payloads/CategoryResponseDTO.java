package com.christianmagnani.bibliotech.payloads;

import java.util.UUID;

public record CategoryResponseDTO(UUID id, String name, String description) {
}