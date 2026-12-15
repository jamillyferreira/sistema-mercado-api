package com.ferreiradev.sistemamercado.client;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {
   boolean existsByEmailAndBusinessId(String email, UUID businessId);

   // unico por mercado/negocio
   boolean existsByDocumentAndBusinessId(String document, UUID businessId);

   Optional<Client> findByIdAndBusinessId(UUID id, UUID businessId);
}
