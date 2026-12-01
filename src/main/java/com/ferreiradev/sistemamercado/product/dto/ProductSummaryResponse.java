package com.ferreiradev.sistemamercado.product.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ferreiradev.sistemamercado.product.enums.UnitType;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record ProductSummaryResponse(
        UUID id,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String internalCode,
        String name,
        String categoryName,
        BigDecimal price,
        UnitType unit,
        int stock,
        Integer stockMinimum,
        boolean active
) {
}
