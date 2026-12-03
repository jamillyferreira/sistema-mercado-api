package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.config.security.JwtService;
import com.ferreiradev.sistemamercado.user.dto.EmployeeRequest;
import com.ferreiradev.sistemamercado.user.dto.UserFilterRequest;
import com.ferreiradev.sistemamercado.user.dto.UserResponse;
import com.ferreiradev.sistemamercado.user.dto.UserStatusResponse;
import com.ferreiradev.sistemamercado.user.enums.Role;
import com.ferreiradev.sistemamercado.user.exception.UsernameAlreadyExistsException;
import com.ferreiradev.sistemamercado.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
   private final UserRepository userRepository;
   private final PasswordEncoder passwordEncoder;
   private final CurrentUser currentUser;
   private final JwtService jwtService;
   private final UserMapper mapper;

   @Transactional
   @PreAuthorize("hasRole('ADMIN')")
   public UserResponse createEmployee(EmployeeRequest request) {
      log.info("Tentativa de criar funcionário: name={}", request.name());
      UUID businessId = currentUser.getBusinessId();
      if (userRepository.existsByUsernameIgnoreCase(request.username())) {
         log.warn("Username já existe no sistema");
         throw new UsernameAlreadyExistsException("Username já está em uso");
      }

      String hashedPassword = passwordEncoder.encode(request.password());
      User employee = User.createEmployee(
              request.name(),
              request.username(),
              hashedPassword,
              businessId
      );

      User savedEmployee = userRepository.save(employee);
      UserResponse userResponse = mapper.toResponse(savedEmployee);

      log.info("Funcionário criado: id={}, businessId={}", savedEmployee.getId(), businessId);
      return userResponse;
   }

   @Transactional
   @PreAuthorize("hasRole('ADMIN')")
   public UserStatusResponse deactivateEmployee(UUID userId) {
      log.info("Tentativa de desativar funcionário: id={}", userId);
      User employee = findEmployeeOrThrow(userId);
      employee.deactivate();
      User updatedEmployee = userRepository.saveAndFlush(employee);

      log.info("Funcionário desativado com sucesso: userId={}",
              updatedEmployee.getId());
      return mapper.toStatusResponse(updatedEmployee);
   }

   @Transactional
   @PreAuthorize("hasRole('ADMIN')")
   public UserStatusResponse activateEmployee(UUID userId) {
      log.info("Tentativa de ativar funcionário: id={}", userId);
      User employee = findEmployeeOrThrow(userId);
      employee.activate();
      User updatedEmployee = userRepository.saveAndFlush(employee);
      log.info("Funcionário ativado com sucesso: userId={}", updatedEmployee.getId());
      return mapper.toStatusResponse(updatedEmployee);
   }

   @Transactional(readOnly = true)
   @PreAuthorize("hasRole('ADMIN')")
   public UserResponse findById(UUID userId) {
      log.info("Busca funcionário por id={}", userId);
      User employee = findEmployeeOrThrow(userId);

      log.info("Funcionário retornado: userId={}, name={}", employee.getId(), employee.getName());
      return mapper.toResponse(employee);
   }

   @Transactional(readOnly = true)
   @PreAuthorize("hasRole('ADMIN')")
   public Page<UserResponse> findAll(UserFilterRequest filterRequest, Pageable pageable) {
      log.info("Consulta funcionários: filtros={}", filterRequest);

      UUID businessId = currentUser.getBusinessId();
      Specification<User> spec = Specification
              .where(UserSpecs.businessId(businessId))
              .and(UserSpecs.role(Role.EMPLOYEE))
              .and(UserSpecs.nameContains(filterRequest.name()))
              .and(UserSpecs.usernameContains(filterRequest.username()))
              .and(UserSpecs.active(filterRequest.active()));

      return userRepository.findAll(spec, pageable).map(mapper::toResponse);
   }

   private User findEmployeeOrThrow(UUID userId) {
      User user = userRepository.findByIdAndBusinessId(userId, currentUser.getBusinessId())
              .orElseThrow(() -> {
                 log.warn("Usuário não encontrado com id={}", userId);
                 return new ResourceNotFoundException("Usuário não encontrado");
              });
      if (user.getRole() != Role.EMPLOYEE) {
         log.warn("Tentativa de alterar usuário que não é funcionário: id={}", userId);
         throw new BusinessException("Usuário não é um funcionário");
      }
      return user;
   }

}
