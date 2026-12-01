package com.ferreiradev.sistemamercado.product.dto;

import com.ferreiradev.sistemamercado.product.enums.UnitType;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

// TODO: add initialStock quando tiver StockMovement
@Builder
public record ProductRequest(
        // opcional
        @Size(max = 50, message = "Código interno deve ter no máximo 50 caracteres")
        String internalCode,

        @NotBlank(message = "Nome do produto é obrigatório")
        @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres")
        String name,

        @NotNull(message = "Categoria é obrigatória")
        UUID categoryId,

        // nao pode ser zero
        @NotNull(message = "Preço é obrigatório")
        @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
        BigDecimal price,

        // opcional
        @DecimalMin(value = "0.00", message = "Custo não pode ser negativo")
        BigDecimal costPrice,

        UnitType unit,

        // opcional
        @Min(value = 0, message = "Estoque mínimo não pode ser negativo")
        Integer stockMinimum

) {
}
