package com.christianmagnani.bibliotech.payloads;

public record LoginResponseDTO(String accessToken, UserResponseDTO user) {
}
