package com.ferreiradev.sistemamercado.product.dto;

import com.ferreiradev.sistemamercado.product.enums.UnitType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record ProductUpdateRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "Nome do produto não pode estar em branco")
        @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres")
        String name,

        @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
        BigDecimal price,

        @DecimalMin(value = "0.00", message = "Custo não pode ser negativo")
        BigDecimal costPrice,

        UUID categoryId,

        @Size(max = 50, message = "Código interno deve ter no máximo 50 caracteres")
        String internalCode,

        UnitType unit,

        @Min(value = 0, message = "Estoque mínimo não pode ser negativo")
        Integer stockMinimum
) {
}
