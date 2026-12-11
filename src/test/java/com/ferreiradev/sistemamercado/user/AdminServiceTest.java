package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.business.BusinessService;
import com.ferreiradev.sistemamercado.business.dto.BusinessResponse;
import com.ferreiradev.sistemamercado.business.dto.BusinessUpdateRequest;
import com.ferreiradev.sistemamercado.common.exception.EmailAlreadyExistsException;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.user.dto.AdminProfileResponse;
import com.ferreiradev.sistemamercado.user.dto.AdminProfileUpdateRequest;
import com.ferreiradev.sistemamercado.user.dto.UserResponse;
import com.ferreiradev.sistemamercado.user.exception.UsernameAlreadyExistsException;
import com.ferreiradev.sistemamercado.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

   @Mock
   private BusinessService businessService;

   @Mock
   private UserRepository userRepository;

   @Mock
   private CurrentUser currentUser;

   @Mock
   private UserMapper userMapper;

   @InjectMocks
   private AdminService adminService;

   @Test
   void getAdminProfile_DeveRetornarPerfilDoAdminComSucesso() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();

      User user = mock(User.class);
      UserResponse userResponse = mock(UserResponse.class);
      BusinessResponse businessResponse = mock(BusinessResponse.class);

      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(user));
      when(userMapper.toResponse(user)).thenReturn(userResponse);
      when(businessService.findCurrentBusiness()).thenReturn(businessResponse);

      AdminProfileResponse result = adminService.getAdminProfile();

      assertThat(result.admin()).isSameAs(userResponse);
      assertThat(result.business()).isSameAs(businessResponse);

      verify(userRepository).findByIdAndBusinessId(userId, businessId);
      verify(userMapper).toResponse(user);
      verify(businessService).findCurrentBusiness();
   }

   @Test
   void getAdminProfile_DeveLancarExcecao_QuandoNaoEncontrado() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> adminService.getAdminProfile())
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Usuário não encontrado");

      verify(userRepository).findByIdAndBusinessId(userId, businessId);
      verifyNoInteractions(userMapper, businessService);
   }

   @Test
   void updateProfile_DeveAtualizarPerfilDoAdminComSucesso() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      User user = mock(User.class);
      UserResponse userResponse = UserResponse.builder().name("Novo nome").build();
      BusinessResponse businessResponse = BusinessResponse.builder().name("Mercado").build();
      AdminProfileUpdateRequest request = AdminProfileUpdateRequest.builder()
              .name("Novo nome")
              .username(" novo.admin ")
              .email(" NOVO@EXAMPLE.COM ")
              .phone("11999999999")
              .build();

      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessService.findCurrentBusiness()).thenReturn(businessResponse);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(user));
      when(user.getUsername()).thenReturn("admin.atual");
      when(user.getEmail()).thenReturn("atual@example.com");
      when(userRepository.existsByUsernameIgnoreCase("novo.admin")).thenReturn(false);
      when(userRepository.existsByEmailIgnoreCase("novo@example.com")).thenReturn(false);
      when(userRepository.save(user)).thenReturn(user);
      when(userMapper.toResponse(user)).thenReturn(userResponse);

      AdminProfileResponse result = adminService.updateProfile(request);

      assertThat(result.admin()).isSameAs(userResponse);
      assertThat(result.business()).isSameAs(businessResponse);
      verify(user).updateAdminData(request.name(), request.username(), request.email(), request.phone());
      verify(userRepository).save(user);
      verify(userMapper).toResponse(user);
      verify(businessService).findCurrentBusiness();
      verify(businessService, never()).updateBusiness(any());
   }

   @Test
   void updateProfile_DeveAtualizarNegocioQuandoEnviado() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      User user = mock(User.class);
      BusinessUpdateRequest businessRequest = BusinessUpdateRequest.builder().name("Novo mercado").build();
      BusinessResponse businessResponse = BusinessResponse.builder().name("Novo mercado").build();
      AdminProfileUpdateRequest request = AdminProfileUpdateRequest.builder()
              .business(businessRequest)
              .build();

      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessService.updateBusiness(businessRequest)).thenReturn(businessResponse);
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(user));
      when(userRepository.save(user)).thenReturn(user);
      when(userMapper.toResponse(user)).thenReturn(UserResponse.builder().build());

      AdminProfileResponse result = adminService.updateProfile(request);

      assertThat(result.business()).isSameAs(businessResponse);
      verify(businessService).updateBusiness(businessRequest);
      verify(businessService, never()).findCurrentBusiness();
      verify(user).updateAdminData(null, null, null, null);
      verify(userRepository).save(user);
   }

   @Test
   void updateProfile_DeveLancarExcecao_QuandoUsernameJaExiste() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      User user = mock(User.class);
      AdminProfileUpdateRequest request = AdminProfileUpdateRequest.builder()
              .username("outro.admin")
              .email("novo@example.com")
              .build();

      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessService.findCurrentBusiness()).thenReturn(BusinessResponse.builder().build());
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(user));
      when(user.getUsername()).thenReturn("admin.atual");
      when(userRepository.existsByUsernameIgnoreCase("outro.admin")).thenReturn(true);

      assertThatThrownBy(() -> adminService.updateProfile(request))
              .isInstanceOf(UsernameAlreadyExistsException.class)
              .hasMessage("Username já está em uso");

      verify(userRepository, never()).existsByEmailIgnoreCase(any());
      verify(user, never()).updateAdminData(any(), any(), any(), any());
      verify(userRepository, never()).save(any());
      verifyNoInteractions(userMapper);
   }

   @Test
   void updateProfile_DeveLancarExcecao_QuandoEmailJaExiste() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      User user = mock(User.class);
      AdminProfileUpdateRequest request = AdminProfileUpdateRequest.builder()
              .email("outro@example.com")
              .build();

      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessService.findCurrentBusiness()).thenReturn(BusinessResponse.builder().build());
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.of(user));
      when(user.getEmail()).thenReturn("atual@example.com");
      when(userRepository.existsByEmailIgnoreCase("outro@example.com")).thenReturn(true);

      assertThatThrownBy(() -> adminService.updateProfile(request))
              .isInstanceOf(EmailAlreadyExistsException.class)
              .hasMessage("E-mail já está em uso");

      verify(user, never()).updateAdminData(any(), any(), any(), any());
      verify(userRepository, never()).save(any());
      verifyNoInteractions(userMapper);
   }

   @Test
   void updateProfile_DeveLancarExcecao_QuandoAdminNaoEncontrado() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessService.findCurrentBusiness()).thenReturn(BusinessResponse.builder().build());
      when(userRepository.findByIdAndBusinessId(userId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> adminService.updateProfile(AdminProfileUpdateRequest.builder().build()))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Usuário não encontrado");

      verify(userRepository, never()).save(any());
      verifyNoInteractions(userMapper);
   }
}