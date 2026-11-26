package com.ferreiradev.sistemamercado.product;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

   @EntityGraph(attributePaths = "category")
   Optional<Product> findByIdAndBusinessId(UUID id, UUID businessId);

   Optional<Product> findByBusinessId(UUID businessId);

}
