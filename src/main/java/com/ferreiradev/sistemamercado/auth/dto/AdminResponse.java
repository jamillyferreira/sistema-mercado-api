package com.ferreiradev.sistemamercado.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ferreiradev.sistemamercado.user.enums.Role;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record AdminResponse(
        UUID id,
        String name,
        String email,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String username,   // pode ser null para admin
        Role role,
        UUID businessId,
        Instant createdAt
) {
}
