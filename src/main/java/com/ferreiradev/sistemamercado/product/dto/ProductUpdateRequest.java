package com.ferreiradev.sistemamercado.product.dto;

import com.ferreiradev.sistemamercado.product.enums.UnitType;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record ProductUpdateRequest(
        String name,
        BigDecimal price,
        BigDecimal costPrice,
        UUID categoryId,
        String internalCode,
        UnitType unit,
        Integer stockMinimum
) {
}
