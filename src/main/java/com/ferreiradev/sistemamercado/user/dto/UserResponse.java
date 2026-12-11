package com.ferreiradev.sistemamercado.user.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ferreiradev.sistemamercado.user.enums.Role;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserResponse(
        UUID id,
        String name,
        String username,
        String email,
        String phone,
        Role role,
        boolean active,
        Instant createdAt
) {
}
