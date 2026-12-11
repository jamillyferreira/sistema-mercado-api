package com.ferreiradev.sistemamercado.user.dto;

import com.ferreiradev.sistemamercado.business.dto.BusinessResponse;

public record AdminProfileResponse(
        UserResponse admin,
        BusinessResponse business
) {
}
