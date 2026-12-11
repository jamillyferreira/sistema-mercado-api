package com.ferreiradev.sistemamercado.user.dto;

import lombok.Builder;

@Builder
public record UserFilterRequest(
        String name,
        String username,
        Boolean active
) {
}
