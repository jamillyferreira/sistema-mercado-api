package com.ferreiradev.sistemamercado.user;


import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.user.dto.*;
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
@PreAuthorize("hasRole('ADMIN')")
public class EmployeeService {
   private final UserRepository userRepository;
   private final PasswordEncoder passwordEncoder;
   private final CurrentUser currentUser;
   private final UserMapper mapper;

   @Transactional
   public UserResponse createEmployee(EmployeeCreateRequest request) {
      log.info("Tentativa de criar funcionário");
      UUID businessId = currentUser.getBusinessId();
      String username = request.username().trim();
      if (userRepository.existsByUsernameIgnoreCase(username)) {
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
   public UserResponse updateEmployee(UUID employeeId, EmployeeUpdateRequest request) {
      log.info("Tentativa de atualizar funcionário: id={}", employeeId);
      User employee = findEmployeeOrThrow(employeeId);

      // verifica se username foi enviado e é diferente do atual
      if (request.username() != null && !request.username().isBlank()) {
         String username = request.username().trim();
         if (!username.equalsIgnoreCase(employee.getUsername())
                 && userRepository.existsByUsernameIgnoreCase(username)) {
            log.warn("Username já existe no sistema");
            throw new UsernameAlreadyExistsException("Username já está em uso");
         }
      }
      // atualiza o funcionario
      employee.updateEmployeeData(request.name(), request.username(), request.phone());

      User updatedUser = userRepository.saveAndFlush(employee);
      return mapper.toResponse(updatedUser);
   }

   @Transactional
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
   public UserStatusResponse activateEmployee(UUID userId) {
      log.info("Tentativa de ativar funcionário: id={}", userId);
      User employee = findEmployeeOrThrow(userId);
      employee.activate();
      User updatedEmployee = userRepository.saveAndFlush(employee);
      log.info("Funcionário ativado com sucesso: userId={}", updatedEmployee.getId());
      return mapper.toStatusResponse(updatedEmployee);
   }

   @Transactional(readOnly = true)
   public UserResponse findByIdEmployee(UUID userId) {
      log.info("Busca funcionário por id={}", userId);
      User employee = findEmployeeOrThrow(userId);

      log.info("Funcionário retornado: userId={}, name={}", employee.getId(), employee.getName());
      return mapper.toResponse(employee);
   }

   @Transactional(readOnly = true)
   public Page<UserResponse> findAllEmployee(UserFilterRequest filterRequest, Pageable pageable) {
      log.info("Consulta funcionários filtros");

      UUID businessId = currentUser.getBusinessId();
      Specification<User> spec = Specification
              .where(UserSpecs.businessId(businessId))
              .and(UserSpecs.role(Role.EMPLOYEE))
              .and(UserSpecs.nameContains(filterRequest.name()))
              .and(UserSpecs.usernameContains(filterRequest.username()))
              .and(UserSpecs.active(filterRequest.active()));

      return userRepository.findAll(spec, pageable).map(mapper::toResponse);
   }

   private User findUserOrThrow(UUID userId) {
      return userRepository.findByIdAndBusinessId(userId, currentUser.getBusinessId())
              .orElseThrow(() -> {
                 log.warn("Usuário não encontrado com id={}", userId);
                 return new ResourceNotFoundException("Usuário não encontrado");
              });
   }

   private User findEmployeeOrThrow(UUID userId) {
      User user = findUserOrThrow(userId);
      if (user.getRole() != Role.EMPLOYEE) {
         log.warn("Tentativa de alterar usuário que não é funcionário: id={}", userId);
         throw new ResourceNotFoundException("Usuário não encontrado");
      }
      return user;
   }

}
