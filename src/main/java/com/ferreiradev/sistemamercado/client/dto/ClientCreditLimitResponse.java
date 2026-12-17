package com.ferreiradev.sistemamercado.client.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClientCreditLimitResponse(
        UUID id,
        String name,
        BigDecimal creditLimit,
        Instant updatedAt,
        AuditUser updatedBy

) {

}
