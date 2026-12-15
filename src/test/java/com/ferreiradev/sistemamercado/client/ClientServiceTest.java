package com.ferreiradev.sistemamercado.client;

import com.ferreiradev.sistemamercado.client.dto.ClientCreateRequest;
import com.ferreiradev.sistemamercado.client.dto.ClientDetailResponse;
import com.ferreiradev.sistemamercado.client.dto.ClientUpdateRequest;
import com.ferreiradev.sistemamercado.client.mapper.ClientMapper;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.user.User;
import com.ferreiradev.sistemamercado.user.UserRepository;
import com.ferreiradev.sistemamercado.user.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

   @Mock
   private ClientRepository clientRepository;

   @Mock
   private UserRepository userRepository;

   @Mock
   private CurrentUser currentUser;

   @Mock
   private ClientMapper mapper;

   @InjectMocks
   private ClientService clientService;

   @BeforeEach
   void setUp() {
   }

   @Test
   void create_AdminCriaClienteComLimiteDefinido() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();

      // user logado
      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.getRole()).thenReturn(Role.ADMIN);
      when(currentUser.isAdmin()).thenReturn(true);

      var request = ClientCreateRequest.builder()
              .name("John Doe")
              .phone("9123456789")
              .creditLimit(new BigDecimal("400.00"))
              .build();

      var auditUser = new ClientDetailResponse.AuditUser(userId.toString(), Role.ADMIN.name());
      Instant now = Instant.now();

      var response = ClientDetailResponse.builder()
              .id(UUID.randomUUID().toString())
              .name("John Doe")
              .phone("9123456789")
              .email(null)
              .address(null)
              .cep(null)
              .document(null)
              .note(null)
              .creditLimit("400.00")
              .active(true)
              .createdAt(now)
              .createdBy(auditUser)
              .updatedAt(now)
              .updatedBy(auditUser)
              .build();

      when(clientRepository.save((any(Client.class)))).thenAnswer(invocation -> invocation.getArgument(0));
      when(mapper.toDetailResponse(any(Client.class),
              any(ClientDetailResponse.AuditUser.class),
              any(ClientDetailResponse.AuditUser.class)
      )).thenReturn(response);

      ClientDetailResponse result = clientService.create(request);
      assertThat(result).isSameAs(response);

      ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);
      verify(clientRepository).save(clientCaptor.capture());
      Client savedClient = clientCaptor.getValue();

      assertThat(savedClient.getName()).isEqualTo(request.name());
      assertThat(savedClient.getPhone()).isEqualTo(request.phone());
      assertThat(savedClient.getCreditLimit()).isEqualByComparingTo("400.00");
      assertThat(savedClient.getBusinessId()).isEqualTo(businessId);
      assertThat(savedClient.isActive()).isTrue();


      verify(mapper).toDetailResponse(savedClient, auditUser, auditUser);
      verifyNoInteractions(userRepository);
   }

   @Test
   void create_EmployeeCriaClienteSemLimiteDefinido() {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();

      // user logado
      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.getRole()).thenReturn(Role.EMPLOYEE);

      var request = ClientCreateRequest.builder()
              .name("Jane Smith")
              .phone("9123456789")
              .build();

      var auditUser = new ClientDetailResponse.AuditUser(userId.toString(), Role.EMPLOYEE.name());
      Instant now = Instant.now();

      var response = ClientDetailResponse.builder()
              .id(UUID.randomUUID().toString())
              .name("Jane Smith")
              .phone("9123456789")
              .email(null)
              .address(null)
              .cep(null)
              .document(null)
              .note(null)
              .creditLimit("0.00")
              .active(true)
              .createdAt(now)
              .createdBy(auditUser)
              .updatedAt(now)
              .updatedBy(auditUser)
              .build();

      when(clientRepository.save((any(Client.class)))).thenAnswer(invocation -> invocation.getArgument(0));
      when(mapper.toDetailResponse(any(Client.class),
              any(ClientDetailResponse.AuditUser.class),
              any(ClientDetailResponse.AuditUser.class)
      )).thenReturn(response);

      ClientDetailResponse result = clientService.create(request);
      assertThat(result).isSameAs(response);

      ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);
      verify(clientRepository).save(clientCaptor.capture());
      Client savedClient = clientCaptor.getValue();

      assertThat(savedClient.getName()).isEqualTo(request.name());
      assertThat(savedClient.getPhone()).isEqualTo(request.phone());
      assertThat(savedClient.getCreditLimit()).isEqualByComparingTo("0.00");
      assertThat(savedClient.getBusinessId()).isEqualTo(businessId);
      assertThat(savedClient.isActive()).isTrue();

      verify(mapper).toDetailResponse(savedClient, auditUser, auditUser);
      verifyNoInteractions(userRepository);
   }

   @Test
   void create_EmployeeNaoPodeCriarClienteComLimiteDefinido() {
      var request = ClientCreateRequest.builder()
              .name("Jane Smith")
              .phone("9123456789")
              .creditLimit(new BigDecimal("400.00"))
              .build();

      when(currentUser.isAdmin()).thenReturn(false);
      assertThatThrownBy(() -> clientService.create(request))
              .isInstanceOf(BusinessException.class)
              .hasMessage("Apenas o admin pode definir o limite de fiado");

      verify(clientRepository, never()).save(any());
      verifyNoInteractions(userRepository, mapper);
   }

   @ParameterizedTest
   @EnumSource(Role.class)
   void update_DeveAtualizarDadosDoClienteComSucesso(Role role) {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      UUID clientId = UUID.randomUUID();

      // user logado
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getRole()).thenReturn(Role.ADMIN);

      Client client = mock(Client.class);
      when(client.getCreatedBy()).thenReturn(userId);
      when(client.getUpdatedBy()).thenReturn(userId);

      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.of(client));
      when(clientRepository.saveAndFlush(client)).thenReturn(client);

      // dados
      var request = ClientUpdateRequest.builder()
              .name("New Name")
              .phone("9876543210")
              .build();

      var auditUser = new ClientDetailResponse.AuditUser(userId.toString(), Role.ADMIN.name());
      var response = ClientDetailResponse.builder().id(clientId.toString()).build();
      when(mapper.toDetailResponse(client, auditUser, auditUser)).thenReturn(response);

      ClientDetailResponse result = clientService.update(clientId, request);
      assertThat(result).isSameAs(response);

      verify(client).updatePartialData(
              request.name(),
              request.phone(),
              request.email(),
              request.address(),
              request.cep(),
              request.document(),
              request.note()
      );
      verifyNoInteractions(userRepository);
   }
}