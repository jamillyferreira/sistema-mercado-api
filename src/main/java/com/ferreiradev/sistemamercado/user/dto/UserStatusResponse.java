package com.ferreiradev.sistemamercado.user.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record UserStatusResponse(
        UUID id,
        String name,
        boolean active,
        Instant updatedAt
) {
}
