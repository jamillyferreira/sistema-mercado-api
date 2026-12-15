package com.ferreiradev.sistemamercado.client.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ClientCreateRequest(
        @NotBlank(message = "O nome do cliente é obrigatório")
        @Size(max = 150, message = "O nome do cliente deve ter no máximo 150 caracteres")
        String name,

        @NotBlank(message = "O telefone do cliente é obrigatório")
        @Size(max = 11, message = "O telefone do cliente deve ter no máximo 11 caracteres")
        String phone,

        // Limite de fiado opcional (padrao = 0.00), apenas o admin pode definir
        BigDecimal creditLimit
) {
}
