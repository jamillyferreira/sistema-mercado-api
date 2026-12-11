package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.user.dto.EmployeeCreateRequest;
import com.ferreiradev.sistemamercado.user.dto.UserFilterRequest;
import com.ferreiradev.sistemamercado.user.dto.UserResponse;
import com.ferreiradev.sistemamercado.user.dto.UserStatusResponse;
import com.ferreiradev.sistemamercado.user.enums.Role;
import com.ferreiradev.sistemamercado.user.exception.UsernameAlreadyExistsException;
import com.ferreiradev.sistemamercado.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
   @Mock
   private UserRepository userRepository;

   @Mock
   private CurrentUser currentUser;

   @Mock
   private PasswordEncoder passwordEncoder;

   @Mock
   private UserMapper mapper;

   @InjectMocks
   private EmployeeService employeeService;


   @Test
   void createEmployee_DeveCriarFuncionarioComSucesso() {
      UUID businessId = UUID.randomUUID();
      UUID userId = UUID.randomUUID();
      var request = EmployeeCreateRequest.builder()
              .name("Ana Caroline")
              .username("carol.brito")
              .password("carol123")
              .build();

      UserResponse response = UserResponse.builder()
              .id(userId)
              .name(request.name())
              .username(request.username())
              .role(Role.EMPLOYEE)
              .active(true)
              .createdAt(Instant.now())
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.existsByUsernameIgnoreCase(request.username())).thenReturn(false);
      when(passwordEncoder.encode(request.password())).thenReturn("hash-bcrypt");
      when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
      when(mapper.toResponse(any(User.class))).thenReturn(response);

      UserResponse result = employeeService.createEmployee(request);
      ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
      verify(userRepository).save(captor.capture());
      User savedEmployee = captor.getValue();

      assertThat(result).isEqualTo(response);
      assertThat(savedEmployee.getName()).isEqualTo(request.name());
      assertThat(savedEmployee.getUsername()).isEqualTo(request.username());
      assertThat(savedEmployee.getRole()).isEqualTo(Role.EMPLOYEE);
      assertThat(savedEmployee.getBusinessId()).isEqualTo(businessId);
      assertThat(savedEmployee.getPasswordHash()).isEqualTo("hash-bcrypt");
      assertThat(savedEmployee.getPasswordHash()).isNotEqualTo(request.password());
   }

   @Test
   void createEmployee_DeveLancarExcecao_QuandoExisteUsername() {
      UUID businessId = UUID.randomUUID();

      var request = EmployeeCreateRequest.builder()
              .name("Ana Caroline")
              .username("carol.brito")
              .password("carol123")
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.existsByUsernameIgnoreCase(request.username())).thenReturn(true);

      assertThrows(UsernameAlreadyExistsException.class, () -> employeeService.createEmployee(request));
      verifyNoInteractions(mapper, passwordEncoder);
      verify(userRepository, never()).save(any(User.class));

   }

   @Test
   void deactivateEmployee_DeveDesativarFuncionarioComSucesso() {
      UUID businessId = UUID.randomUUID();
      UUID userId = UUID.randomUUID();
      User user = mock(User.class);
      UserStatusResponse response = UserStatusResponse.builder()
              .id(userId)
              .name("Caroline")
              .updatedAt(Instant.now())
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(user));
      when(user.getRole()).thenReturn(Role.EMPLOYEE);
      when(userRepository.saveAndFlush(user)).thenReturn(user);
      when(mapper.toStatusResponse(user)).thenReturn(response);

      UserStatusResponse result = employeeService.deactivateEmployee(userId);

      assertEquals(response, result);
      InOrder inOrder = inOrder(user, userRepository);
      inOrder.verify(user).deactivate();
      inOrder.verify(userRepository).saveAndFlush(user);
      verifyNoInteractions(passwordEncoder);
   }

   @Test
   void activateEmployee_DeveAtivarFuncionarioComSucesso() {
      UUID businessId = UUID.randomUUID();
      UUID userId = UUID.randomUUID();
      User user = mock(User.class);

      UserStatusResponse response = UserStatusResponse.builder()
              .id(userId)
              .name("Caroline")
              .updatedAt(Instant.now())
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(user));
      when(user.getRole()).thenReturn(Role.EMPLOYEE);
      when(userRepository.saveAndFlush(user)).thenReturn(user);
      when(mapper.toStatusResponse(user)).thenReturn(response);

      UserStatusResponse result = employeeService.activateEmployee(userId);
      assertEquals(response, result);
      verify(user).activate();
      verify(userRepository).saveAndFlush(user);
      verifyNoInteractions(passwordEncoder);
   }

   @Test
   void deactivateEmployee_DeveLancarExcecao_QuandoFuncionaroNaoExiste() {
      UUID businessId = UUID.randomUUID();
      UUID userId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.empty());

      assertThrows(ResourceNotFoundException.class, () -> employeeService.deactivateEmployee(userId));

      verify(userRepository, never()).saveAndFlush(any());
   }

   @Test
   void deactivateEmployee_DeveLancarExcecao_QuandoUsuarioForAdmin() {
      UUID businessId = UUID.randomUUID();
      UUID userId = UUID.randomUUID();
      User admin = mock(User.class);

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(admin));
      when(admin.getRole()).thenReturn(Role.ADMIN);

      assertThrows(ResourceNotFoundException.class, () -> employeeService.deactivateEmployee(userId));
      verify(admin, never()).deactivate();
      verify(userRepository, never()).saveAndFlush(any());
   }

   @Test
   void findById_DeveRetornarFuncionarioComSucesso() {
      UUID businessId = UUID.randomUUID();
      UUID userId = UUID.randomUUID();
      User employee = mock(User.class);
      UserResponse response = mock(UserResponse.class);

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(employee));
      when(employee.getRole()).thenReturn(Role.EMPLOYEE);
      when(mapper.toResponse(employee)).thenReturn(response);

      UserResponse result = employeeService.findByIdEmployee(userId);
      assertEquals(response, result);

      verify(userRepository).findByIdAndBusinessId(userId, businessId);
      verifyNoInteractions(passwordEncoder);
   }

   @Test
   void findById_DeveLancarExcecao_QuandoFuncionarioNaoEncotrado() {
      UUID businessId = UUID.randomUUID();
      UUID userId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.empty());

      assertThrows(ResourceNotFoundException.class, () -> employeeService.findByIdEmployee(userId));
      verifyNoInteractions(passwordEncoder, mapper);
   }

   @Test
   void findAll_deveRetornarPaginaMapeada() {
      UUID businessId = UUID.randomUUID();
      Pageable pageable = PageRequest.of(0, 10);
      UserFilterRequest filterRequest = UserFilterRequest.builder()
              .name("Ana Caroline")
              .username("ana")
              .active(true)
              .build();
      User user1 = mock(User.class);
      User user2 = mock(User.class);
      UserResponse response1 = mock(UserResponse.class);
      UserResponse response2 = mock(UserResponse.class);
      Page<User> page = new PageImpl<>(List.of(user1, user2), pageable, 2);

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findAll(ArgumentMatchers.<Specification<User>>any(), eq(pageable))).thenReturn(page);
      when(mapper.toResponse(user1)).thenReturn(response1);
      when(mapper.toResponse(user2)).thenReturn(response2);

      Page<UserResponse> result = employeeService.findAllEmployee(filterRequest, pageable);
      assertThat(result.getContent()).containsExactly(response1, response2);
      assertThat(page.getTotalElements()).isEqualTo(2);
      assertThat(result.getNumber()).isZero();
      assertThat(result.getSize()).isEqualTo(10);

      verify(userRepository).findAll(ArgumentMatchers.<Specification<User>>any(), eq(pageable));
   }

   @Test
   void findAll_deveRetornarPaginaVazia_quandoNaoHaFuncionarios() {
      Pageable pageable = PageRequest.of(0, 10);
      UserFilterRequest filter = new UserFilterRequest(null, null, null);

      when(currentUser.getBusinessId()).thenReturn(UUID.randomUUID());
      when(userRepository.findAll(ArgumentMatchers.<Specification<User>>any(), eq(pageable)))
              .thenReturn(Page.empty(pageable));

      Page<UserResponse> result = employeeService.findAllEmployee(filter, pageable);

      assertThat(result.getContent()).isEmpty();
      assertThat(result.getTotalElements()).isZero();
      verifyNoInteractions(mapper);
   }
}