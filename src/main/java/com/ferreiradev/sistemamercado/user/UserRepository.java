package com.ferreiradev.sistemamercado.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {
   boolean existsByEmailIgnoreCase(String email);

   boolean existsByUsernameIgnoreCase(String username);

   Optional<User> findByEmailIgnoreCase(String email);

   Optional<User> findByUsernameIgnoreCase(String username);

   Optional<User> findByIdAndBusinessId(UUID id,  UUID businessId);

   @Override
   Page<User> findAll(Specification<User> spec, Pageable pageable);

}
