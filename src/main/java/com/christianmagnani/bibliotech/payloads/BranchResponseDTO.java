package com.christianmagnani.bibliotech.payloads;

import java.time.LocalTime;
import java.util.UUID;

public record BranchResponseDTO(UUID id, String name, AddressDTO address,
                                String phoneNumber, String email,
                                LocalTime openingTime, LocalTime closingTime) {
}