package com.ferreiradev.sistemamercado.client.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ClientStatusResponse(
        UUID id,
        String name,
        String phone,
        boolean active,
        Instant updateAt
) {
}
