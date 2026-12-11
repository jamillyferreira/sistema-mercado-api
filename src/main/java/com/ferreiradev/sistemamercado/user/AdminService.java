package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.business.BusinessService;
import com.ferreiradev.sistemamercado.business.dto.BusinessResponse;
import com.ferreiradev.sistemamercado.common.exception.ResourceConflictException;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.user.dto.AdminProfileResponse;
import com.ferreiradev.sistemamercado.user.dto.AdminProfileUpdateRequest;
import com.ferreiradev.sistemamercado.user.dto.UserResponse;
import com.ferreiradev.sistemamercado.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {
   private final BusinessService businessService;
   private final UserRepository userRepository;
   private final CurrentUser currentUser;
   private final UserMapper userMapper;

   @Transactional(readOnly = true)
   public AdminProfileResponse getAdminProfile() {
      User user = findCurrentUserOrThrow();
      UserResponse admin = userMapper.toResponse(user);
      BusinessResponse business = businessService.findCurrentBusiness();
      return new AdminProfileResponse(admin, business);
   }

   @Transactional
   public AdminProfileResponse updateProfile(AdminProfileUpdateRequest request) {
      log.info("Iniciando atualização do perfil do admin");

      //atualiza o negocio se veio no request, senão só busca o atual
      BusinessResponse business = request.business() != null
              ? businessService.updateBusiness(request.business())
              : businessService.findCurrentBusiness();

      User admin = findCurrentUserOrThrow();

      // só consulta o banco se foi enviado e mudou
      if (request.username() != null && !request.username().isBlank()) {
         String username = request.username().trim();
         if (!username.equalsIgnoreCase(admin.getUsername()) && userRepository.existsByUsernameIgnoreCase(username)) {
            log.warn("Username já existe no sistema");
            throw new ResourceConflictException("Username já está em uso");
         }
      }
      // só consulta o banco se foi enviado e mudou
      if (request.email() != null && !request.email().isBlank()) {
         String email = request.email().trim().toLowerCase();
         if (!email.equals(admin.getEmail()) && userRepository.existsByEmailIgnoreCase(email)) {
            log.warn("Email já existe no sistema");
            throw new ResourceConflictException("E-mail já está em uso");
         }
      }

      admin.updateAdminData(
              request.name(),
              request.username(),
              request.email(),
              request.phone()
      );

      User updatedAdmin = userRepository.save(admin);
      UserResponse adminResponse = userMapper.toResponse(updatedAdmin);

      log.info("Perfil do admin atualizado com sucesso");
      return new AdminProfileResponse(adminResponse, business);
   }

   private User findCurrentUserOrThrow() {
      UUID userId = currentUser.getUserId();
      UUID businessId = currentUser.getBusinessId();
      return userRepository.findByIdAndBusinessId(userId, businessId)
              .orElseThrow(() -> {
                 log.warn("Usuário não encontrado com id={}", userId);
                 return new ResourceNotFoundException("Usuário não encontrado");
              });
   }
}
