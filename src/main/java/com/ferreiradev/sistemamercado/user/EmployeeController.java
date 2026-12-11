package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.user.dto.*;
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
@RequestMapping("/api/employees")
@PreAuthorize("hasRole('ADMIN')")
public class EmployeeController {
   private final EmployeeService employeeService;

   @PostMapping
   public ResponseEntity<UserResponse> create(@RequestBody @Valid EmployeeCreateRequest request) {
      UserResponse userResponse = employeeService.createEmployee(request);
      return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
   }

   @PatchMapping("/{id}/deactivate")
   public ResponseEntity<UserStatusResponse> deactivate(@PathVariable UUID id) {
      UserStatusResponse userStatusResponse = employeeService.deactivateEmployee(id);
      return ResponseEntity.status(HttpStatus.OK).body(userStatusResponse);
   }

   @PatchMapping("/{id}/activate")
   public ResponseEntity<UserStatusResponse> activate(@PathVariable UUID id) {
      UserStatusResponse userStatusResponse = employeeService.activateEmployee(id);
      return ResponseEntity.status(HttpStatus.OK).body(userStatusResponse);
   }

   @GetMapping("/{id}")
   public ResponseEntity<UserResponse> findById(@PathVariable UUID id) {
      UserResponse response = employeeService.findByIdEmployee(id);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping
   public Page<UserResponse> findAll(
           UserFilterRequest filterRequest,
           @PageableDefault(size = 10, sort = "name") Pageable pageable) {
      return employeeService.findAllEmployee(filterRequest, pageable);
   }

   @PatchMapping("/{id}")
   public ResponseEntity<UserResponse> update(@PathVariable UUID id, @RequestBody @Valid EmployeeUpdateRequest request) {
      UserResponse userResponse = employeeService.updateEmployee(id, request);
      return ResponseEntity.status(HttpStatus.OK).body(userResponse);
   }
}
