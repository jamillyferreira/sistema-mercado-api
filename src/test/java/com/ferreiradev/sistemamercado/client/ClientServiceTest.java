package com.ferreiradev.sistemamercado.client;

import com.ferreiradev.sistemamercado.client.dto.*;
import com.ferreiradev.sistemamercado.client.mapper.ClientMapper;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

      var auditUser = new AuditUser(userId, Role.ADMIN);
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
              any(AuditUser.class),
              any(AuditUser.class)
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

      var auditUser = new AuditUser(userId, Role.EMPLOYEE);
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
              any(AuditUser.class),
              any(AuditUser.class)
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
      when(currentUser.getRole()).thenReturn(role);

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

      var auditUser = new AuditUser(userId, role);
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

   @ParameterizedTest
   @EnumSource(Role.class)
   void update_DeveValidarDocumentoUnicoQuandoInformado(Role role) {
      UUID userId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      UUID clientId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getRole()).thenReturn(role);

      Client client = mock(Client.class);
      when(client.getCreatedBy()).thenReturn(userId);
      when(client.getUpdatedBy()).thenReturn(userId);
      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.of(client));
      when(clientRepository.saveAndFlush(client)).thenReturn(client);

      when(clientRepository.existsByDocumentAndBusinessIdAndIdNot("12345678901", businessId, clientId)).thenReturn(false);
      var request = ClientUpdateRequest.builder()
              .name("New Name")
              .phone("9876543210")
              .document("12345678901")
              .build();

      var auditUser = new AuditUser(userId, role);
      var response = ClientDetailResponse.builder().id(clientId.toString()).build();
      when(mapper.toDetailResponse(client, auditUser, auditUser)).thenReturn(response);

      clientService.update(clientId, request);
      verify(clientRepository).existsByDocumentAndBusinessIdAndIdNot("12345678901", businessId, clientId);
   }

   @Test
   void update_DeveLancarExcecaoQuandoDocumentoJaCadastrado() {
      UUID businessId = UUID.randomUUID();
      UUID clientId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);

      Client client = mock(Client.class);
      when(clientRepository.existsByDocumentAndBusinessIdAndIdNot("12345678901", businessId, clientId)).thenReturn(true);

      var request = ClientUpdateRequest.builder()
              .name("New Name")
              .phone("9876543210")
              .document("12345678901")
              .build();

      assertThatThrownBy(() -> clientService.update(clientId, request))
              .isInstanceOf(BusinessException.class)
              .hasMessage("Documento já cadastrado no sistema");

      verify(client, never()).updatePartialData(any(), any(), any(), any(), any(), any(), any());
      verify(clientRepository, never()).saveAndFlush(any());
   }

   @Test
   void deactivate_AdminDeveDesativarClienteComSucesso() {
      UUID clientId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      Client client = mock(Client.class);
      ClientStatusResponse response = ClientStatusResponse.builder().id(clientId).build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(true);
      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.of(client));
      when(clientRepository.saveAndFlush(client)).thenReturn(client);
      when(mapper.toStatusResponse(client)).thenReturn(response);

      ClientStatusResponse result = clientService.deactivate(clientId);
      assertEquals(response, result);
      verify(client).deactivate();
      verify(clientRepository).saveAndFlush(client);
      verifyNoInteractions(userRepository);

   }

   @Test
   void deactivate_DeveLancarExcecaoQuandoClienteNaoEncontrado() {
      UUID clientId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(true);
      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> clientService.deactivate(clientId))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Cliente não encontrado");

      verify(clientRepository, never()).saveAndFlush(any());
      verifyNoInteractions(userRepository, mapper);
   }

   @Test
   void deactivate_EmployeeNaoPodeDesativarCliente() {
      when(currentUser.isAdmin()).thenReturn(false);

      assertThatThrownBy(() -> clientService.deactivate(UUID.randomUUID()))
              .isInstanceOf(AccessDeniedException.class);

      verify(clientRepository, never()).saveAndFlush(any());
   }

   @Test
   void activate_AdminDeveAtivarClienteComSucesso() {
      UUID clientId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      Client client = mock(Client.class);
      ClientStatusResponse response = ClientStatusResponse.builder().id(clientId).build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(true);
      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.of(client));
      when(clientRepository.saveAndFlush(client)).thenReturn(client);
      when(mapper.toStatusResponse(client)).thenReturn(response);

      ClientStatusResponse result = clientService.activate(clientId);
      assertEquals(response, result);
      verify(client).activate();
      verify(clientRepository).saveAndFlush(client);
      verifyNoInteractions(userRepository);
   }

   @Test
   void activate_DeveLancarExcecaoQuandoClienteNaoEncontrado() {
      UUID clientId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(true);
      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> clientService.activate(clientId))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Cliente não encontrado");

      verify(clientRepository, never()).saveAndFlush(any());
      verifyNoInteractions(userRepository, mapper);
   }

   @Test
   void activate_EmployeeNaoPodeAtivarCliente() {
      when(currentUser.isAdmin()).thenReturn(false);

      assertThatThrownBy(() -> clientService.activate(UUID.randomUUID()))
              .isInstanceOf(AccessDeniedException.class);

      verify(clientRepository, never()).saveAndFlush(any());
   }

   @Test
   void findClientById_UserDeveBuscarClienteComSucesso() {
      UUID clientId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();

      Client client = mock(Client.class);

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.of(client));

      var response = ClientDetailResponse.builder().id(clientId.toString()).build();

      when(mapper.toDetailResponse(client, null, null)).thenReturn(response);

      var result = clientService.findClientById(clientId);
      assertThat(result).isEqualTo(response);
      verify(clientRepository).findByIdAndBusinessId(clientId, businessId);
   }

   @Test
   void findClientById_DeveLancarExcecaoQuandoClienteNaoEncontrado() {
      UUID clientId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> clientService.findClientById(clientId))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Cliente não encontrado");

      verifyNoInteractions(mapper, userRepository);
   }

   @Test
   void findAllClients_DeveRetornarPaginaMapeada() {
      UUID businessId = UUID.randomUUID();
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(false);

      Client client = mock(Client.class);
      var request = new ClientFilterRequest("João", "99999", true);
      var summaryResponse = ClientSummaryResponse.builder().id(UUID.randomUUID()).build();

      Pageable pageable = PageRequest.of(0, 10);
      Page<Client> page = new PageImpl<>(List.of(client), pageable, 1);

      when(clientRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
      when(mapper.toSummaryResponse(client)).thenReturn(summaryResponse);

      Page<ClientSummaryResponse> result = clientService.findAllClients(request, pageable);
      assertThat(result.getContent()).containsExactly(summaryResponse);
      assertThat(result.getTotalElements()).isEqualTo(1);
      assertThat(result.getNumber()).isEqualTo(0);
      assertThat(result.getSize()).isEqualTo(10);

      verify(clientRepository).findAll(any(Specification.class), eq(pageable));
      verify(mapper).toSummaryResponse(client);
   }

   @Test
   void updateCreditLimit_AdminDeveAlterarLimiteDeCreditoComSucesso() {
      UUID clientId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      UUID userId = UUID.randomUUID();
      Client client = mock(Client.class);

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.getUserId()).thenReturn(userId);
      when(currentUser.getRole()).thenReturn(Role.ADMIN);
      when(currentUser.isAdmin()).thenReturn(true);

      when(client.getId()).thenReturn(clientId);
      when(client.getCreditLimit()).thenReturn(new BigDecimal("0.00"));
      when(client.getUpdatedBy()).thenReturn(userId);

      var request = new ClientCreditLimitRequest(new BigDecimal("100.00"));
      var auditUser = new AuditUser(userId, Role.ADMIN);
      var response = new ClientCreditLimitResponse(clientId, "User test", request.creditLimit(), Instant.now(), auditUser);

      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.of(client));
      when(clientRepository.saveAndFlush(client)).thenReturn(client);
      when(mapper.toCreditLimitResponse(client, auditUser)).thenReturn(response);

      ClientCreditLimitResponse result = clientService.updateCreditLimit(clientId, request);
      assertThat(result).isEqualTo(response);

      verify(clientRepository).findByIdAndBusinessId(clientId, businessId);
      verify(client).updateCreditLimit(request.creditLimit());
      verify(clientRepository).saveAndFlush(client);
      verify(mapper).toCreditLimitResponse(client, auditUser);
      verifyNoInteractions(userRepository);

   }

   @Test
   void updateCreditLimit_DeveLancarExcecaoQuandoClienteNaoEncontrado() {
      UUID businessId = UUID.randomUUID();
      UUID clientId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(true);

      var request = new ClientCreditLimitRequest(new BigDecimal("100.00"));

      when(clientRepository.findByIdAndBusinessId(clientId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> clientService.updateCreditLimit(clientId, request))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Cliente não encontrado");

      verify(clientRepository).findByIdAndBusinessId(clientId, businessId);
      verify(clientRepository, never()).saveAndFlush(any());
      verifyNoInteractions(mapper, userRepository);
   }

   @Test
   void updateCreditLimit_EmployeeNaoDeveAlterarLimiteDeCredito() {
      UUID businessId = UUID.randomUUID();
      UUID clientId = UUID.randomUUID();

      when(currentUser.isAdmin()).thenReturn(false);

      var request = new ClientCreditLimitRequest(new BigDecimal("100.00"));

      assertThatThrownBy(() -> clientService.updateCreditLimit(clientId, request))
              .isInstanceOf(AccessDeniedException.class)
              .hasMessage("Usuário não tem permissão para essa ação");

      verify(clientRepository, never()).findByIdAndBusinessId(clientId, businessId);
      verify(clientRepository, never()).saveAndFlush(any());
      verifyNoInteractions(mapper, userRepository);
   }


}