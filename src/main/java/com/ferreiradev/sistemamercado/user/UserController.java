package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.user.dto.EmployeeRequest;
import com.ferreiradev.sistemamercado.user.dto.UserFilterRequest;
import com.ferreiradev.sistemamercado.user.dto.UserResponse;
import com.ferreiradev.sistemamercado.user.dto.UserStatusResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class UserController {
   private final UserService userService;

   @PostMapping
   public ResponseEntity<UserResponse> createEmployee(@RequestBody @Valid EmployeeRequest request) {
      UserResponse userResponse = userService.createEmployee(request);
      return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
   }

   @PatchMapping("/{id}/deactivate")
   public ResponseEntity<UserStatusResponse> deactivate(@PathVariable UUID id) {
      UserStatusResponse userStatusResponse = userService.deactivateEmployee(id);
      return ResponseEntity.status(HttpStatus.OK).body(userStatusResponse);
   }

   @PatchMapping("/{id}/activate")
   public ResponseEntity<UserStatusResponse> activate(@PathVariable UUID id) {
      UserStatusResponse userStatusResponse = userService.activateEmployee(id);
      return ResponseEntity.status(HttpStatus.OK).body(userStatusResponse);
   }

   @GetMapping("/{id}")
   public ResponseEntity<UserResponse> getEmployee(@PathVariable UUID id) {
      UserResponse response = userService.findById(id);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping
   public Page<UserResponse> findAllEmployees(
           UserFilterRequest filterRequest,
           @PageableDefault(size = 10, sort = "name") Pageable pageable) {
      return userService.findAll(filterRequest, pageable);
   }

}
