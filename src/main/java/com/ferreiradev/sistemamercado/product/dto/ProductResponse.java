package com.ferreiradev.sistemamercado.product.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ferreiradev.sistemamercado.product.enums.UnitType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Builder
public record ProductResponse(
        UUID id,
        String internalCode,
        String name,
        UUID categoryId,
        String categoryName, // Aqui deve mostrar o nome da categoria e nao o id
        BigDecimal price,
        BigDecimal costPrice,
        UnitType unit,
        int stock,
        Integer stockMinimum,
        boolean active,
        Instant createdAt,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        Instant updatedAt

) {
}
