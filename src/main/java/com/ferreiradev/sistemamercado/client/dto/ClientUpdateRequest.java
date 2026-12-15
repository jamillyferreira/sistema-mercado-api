package com.ferreiradev.sistemamercado.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record ClientUpdateRequest(
        @Size(max = 150, message = "O nome do cliente deve ter no máximo 150 caracteres")
        String name,

        @Size(max = 11, message = "O telefone do cliente deve ter no máximo 11 caracteres")
        String phone,

        @Email(message = "O email do cliente deve ser válido")
        String email,

        @Size(max = 255, message = "O endereço do cliente deve ter no máximo 255 caracteres")
        String address,

        @Size(max = 8, message = "O CEP do cliente deve ter no máximo 8 caracteres")
        String cep,

        @Size(max = 14, message = "O documento do cliente deve ter no máximo 14 caracteres")
        String document,

        @Size(max = 500, message = "A observação do cliente deve ter no máximo 500 caracteres")
        String note
) {
}
