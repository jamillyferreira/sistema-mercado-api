package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.business.BusinessService;
import com.ferreiradev.sistemamercado.user.dto.AdminProfileResponse;
import com.ferreiradev.sistemamercado.user.dto.AdminProfileUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
   private final AdminService adminService;

   @GetMapping("/profile")
   public ResponseEntity<AdminProfileResponse> getProfile() {
      AdminProfileResponse response = adminService.getAdminProfile();
      return ResponseEntity.ok(response);
   }

   @PatchMapping("/profile")
   public ResponseEntity<AdminProfileResponse> updateProfile(@RequestBody @Valid AdminProfileUpdateRequest request) {
      AdminProfileResponse response = adminService.updateProfile(request);
      return ResponseEntity.ok(response);
   }


}
