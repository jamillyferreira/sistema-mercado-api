package com.ferreiradev.sistemamercado.product.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ProductStatusResponse(
        UUID id,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String internalCode,
        String name,
        boolean active,
        Instant updatedAt
) {
}
