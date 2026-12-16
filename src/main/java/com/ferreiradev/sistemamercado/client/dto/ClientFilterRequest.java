package com.ferreiradev.sistemamercado.client.dto;

import lombok.Builder;

@Builder
public record ClientFilterRequest(
        String name,
        String phone,
        Boolean active
) {
}
