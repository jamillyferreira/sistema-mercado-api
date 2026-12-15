package com.ferreiradev.sistemamercado.client;


import com.ferreiradev.sistemamercado.client.dto.ClientCreateRequest;
import com.ferreiradev.sistemamercado.client.dto.ClientDetailResponse;
import com.ferreiradev.sistemamercado.client.dto.ClientResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
