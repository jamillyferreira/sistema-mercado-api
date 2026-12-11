package com.ferreiradev.sistemamercado.business.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record BusinessUpdateRequest(
        @Size(max = 150, message = "O nome do mercado deve ter no máximo 150 caracteres")
        String name,

        @Size(max = 150, message = "O tipo de negócio deve ter no máximo 100 caracteres")
        String businessType,

        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
        String city,

        @Size(max = 2, message = "O estado deve ter no máximo 2 caracteres")
        String state,

        @Size(max = 255, message = "O endereço deve ter no máximo 255 caracteres")
        String address,

        @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
        String phone,

        @Size(max = 14, message = "O CNPJ deve ter no máximo 14 caracteres")
        String cnpj
) {
}
