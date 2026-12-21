package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDateTime;

public record ErrorDTO(String message, LocalDateTime timestamp, int status) {
}