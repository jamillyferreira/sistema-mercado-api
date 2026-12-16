package com.ferreiradev.sistemamercado.client.dto;

import lombok.Builder;

import java.util.UUID;

@Builder
public record ClientSummaryResponse(
        UUID id,
        String name,
        String phone,
        String creditLimit,
        String address,
        boolean active
) {
}
