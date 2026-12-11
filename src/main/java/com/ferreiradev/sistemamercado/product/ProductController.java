package com.ferreiradev.sistemamercado.product;

import com.ferreiradev.sistemamercado.product.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/products")
public class ProductController {
   private final ProductService productService;

   @PostMapping
   public ResponseEntity<ProductResponse> save(@RequestBody @Valid ProductRequest request) {
      ProductResponse response = productService.create(request);
      return ResponseEntity.status(HttpStatus.CREATED).body(response);
   }

   @PatchMapping("/{id}")
   public ResponseEntity<ProductResponse> update(@PathVariable UUID id,
                                                 @RequestBody @Valid ProductUpdateRequest request) {
      ProductResponse response = productService.update(id, request);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @PatchMapping("/{id}/deactivate")
   public ResponseEntity<ProductStatusResponse> deactivate(@PathVariable UUID id) {
      ProductStatusResponse response = productService.deactivate(id);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @PatchMapping("/{id}/activate")
   public ResponseEntity<ProductStatusResponse> activate(@PathVariable UUID id) {
      ProductStatusResponse response = productService.activate(id);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public Page<ProductSummaryResponse> findAll(
           ProductFilterRequest filterRequest,
           @PageableDefault(size = 10, sort = "name") Pageable pageable) {
      return productService.findAll(filterRequest, pageable);
   }

   @GetMapping("/{id}")
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public ResponseEntity<ProductResponse> findById(@PathVariable UUID id) {
      ProductResponse response = productService.findById(id);
      return ResponseEntity.ok(response);
   }

}
