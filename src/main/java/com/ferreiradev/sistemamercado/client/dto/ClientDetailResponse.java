package com.ferreiradev.sistemamercado.client.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ClientDetailResponse(
        String id,
        String name,
        String phone,
        String email,
        String address,
        String cep,
        String document,
        String note,
        String creditLimit,
        boolean active,
        Instant createdAt,
        AuditUser createdBy,
        Instant updatedAt,
        AuditUser updatedBy
) {
   public record AuditUser(String id, String role) {
   }
}
