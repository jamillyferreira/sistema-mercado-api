package com.ferreiradev.sistemamercado.user.dto;

import com.ferreiradev.sistemamercado.business.dto.BusinessUpdateRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record AdminProfileUpdateRequest(
        @Valid
        BusinessUpdateRequest business,

        @Size(min = 3, max = 150, message = "O nome deve ter entre 3 e 150 caracteres")
        String name,

        @Pattern(regexp = "^[a-zA-Z0-9._-]{3,50}$", message = "Username inválido")
        String username,

        @Email(message = "E-mail inválido")
        @Size(max = 150)
        String email,

        @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
        String phone
) {
}
