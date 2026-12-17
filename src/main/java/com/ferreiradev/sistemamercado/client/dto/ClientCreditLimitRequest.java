package com.ferreiradev.sistemamercado.client.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record ClientCreditLimitRequest(
        @DecimalMin(value = "0.00", message = "Limite de fiado deve ser maior ou igual a zero")
        BigDecimal creditLimit
) {
}
