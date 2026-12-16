package com.ferreiradev.sistemamercado.client;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID>, JpaSpecificationExecutor<Client> {
   boolean existsByEmailAndBusinessId(String email, UUID businessId);

   // unico por mercado/negocio
   boolean existsByDocumentAndBusinessIdAndIdNot(String document, UUID businessId, UUID id);

   Optional<Client> findByIdAndBusinessId(UUID id, UUID businessId);

   Page<Client> findAll(Specification<Client> spec, Pageable pageable);
}
