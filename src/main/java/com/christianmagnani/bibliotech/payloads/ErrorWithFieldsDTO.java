package com.christianmagnani.bibliotech.payloads;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorWithFieldsDTO(String message, LocalDateTime timestamp, int status, Map<String, String> errors) {
}