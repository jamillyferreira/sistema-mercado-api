package com.ferreiradev.sistemamercado.client;


import com.ferreiradev.sistemamercado.client.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/clients")
public class ClientController {
   private final ClientService clientService;

   @PostMapping
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public ResponseEntity<ClientDetailResponse> create(@RequestBody @Valid ClientCreateRequest request) {
      ClientDetailResponse response = clientService.create(request);
      return ResponseEntity.status(HttpStatus.CREATED).body(response);
   }

   @PatchMapping("/{id}")
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public ResponseEntity<ClientDetailResponse> update(@PathVariable UUID id,
                                                      @RequestBody @Valid ClientUpdateRequest request) {
      ClientDetailResponse response = clientService.update(id, request);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @PatchMapping("/{id}/deactivate")
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ClientStatusResponse> deactivate(@PathVariable UUID id) {
      ClientStatusResponse response = clientService.deactivate(id);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @PatchMapping("/{id}/activate")
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ClientStatusResponse> activate(@PathVariable UUID id) {
      ClientStatusResponse response = clientService.activate(id);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping("/{id}")
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public ResponseEntity<ClientDetailResponse> findById(@PathVariable UUID id) {
      ClientDetailResponse response = clientService.findClientById(id);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping()
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public Page<ClientSummaryResponse> findAll(
           ClientFilterRequest filterRequest,
           @PageableDefault(size = 10, sort = "name") Pageable pageable) {
      return clientService.findAllClients(filterRequest, pageable);

   }

   @PutMapping("/{id}/credit-limit")
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ClientCreditLimitResponse> updateCreditLimit(
           @PathVariable UUID id, @RequestBody @Valid ClientCreditLimitRequest request) {
      ClientCreditLimitResponse response = clientService.updateCreditLimit(id, request);
      return ResponseEntity.status(HttpStatus.OK).body(response);

   }

}
