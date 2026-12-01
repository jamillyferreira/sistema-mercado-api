package com.ferreiradev.sistemamercado.product.dto;

import lombok.Builder;

import java.util.UUID;

@Builder
public record ProductFilterRequest(
        String name,
        UUID categoryId,
        Boolean active // objeto Boolean pq precisa aceitar null (null = nao filtrar)
) {
}
