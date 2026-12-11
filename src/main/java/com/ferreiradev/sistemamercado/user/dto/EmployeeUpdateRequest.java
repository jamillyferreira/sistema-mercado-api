package com.ferreiradev.sistemamercado.user.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record EmployeeUpdateRequest(
        @Size(min = 3, max = 150, message = "O nome deve ter entre 3 e 150 caracteres")
        String name,

        @Pattern(regexp = "^[a-zA-Z0-9._-]{3,50}$", message = "Username inválido")
        String username,

        @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
        String phone
) {
}
