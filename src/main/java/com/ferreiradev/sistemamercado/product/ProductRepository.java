package com.ferreiradev.sistemamercado.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

   @EntityGraph(attributePaths = "category")
   Optional<Product> findByIdAndBusinessId(UUID id, UUID businessId);

   @EntityGraph(attributePaths = "category")
   Page<Product> findAllByBusinessId(UUID businessId, Pageable pageable);

   @Override
   @EntityGraph(attributePaths = "category")
   Page<Product> findAll(Specification<Product> spec, Pageable pageable);

}
