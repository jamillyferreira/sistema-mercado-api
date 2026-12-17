package com.ferreiradev.sistemamercado.client.dto;

import com.ferreiradev.sistemamercado.user.enums.Role;

import java.util.UUID;

public record AuditUser(UUID id, Role role) { }
