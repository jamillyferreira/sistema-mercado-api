package com.ferreiradev.sistemamercado.business.dto;

import lombok.Builder;

import java.util.UUID;

@Builder
public record BusinessResponse(
        UUID id,
        String name,
        String businessType,
        String city,
        String state,
        String address,
        String phone,
        String cnpj
) {
}
,