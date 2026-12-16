package com.ferreiradev.sistemamercado.client;

import com.ferreiradev.sistemamercado.client.dto.*;
import com.ferreiradev.sistemamercado.client.mapper.ClientMapper;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class ClientService {
   private final ClientRepository clientRepository;
   private final UserRepository userRepository;
   private final CurrentUser currentUser;
   private final ClientMapper clientMapper;

   // cadastro rapido de cliente (nome, telefone e limite de fiado)
   @Transactional
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public ClientDetailResponse create(ClientCreateRequest request) {
      log.info("Tentativa de criar cliente");

      if (request.creditLimit() != null && !currentUser.isAdmin()) {
         log.warn("Usuario sem permissao para criar cliente com limite de credito");
         throw new BusinessException("Apenas o admin pode definir o limite de fiado");
      }
      Client client = Client.createClient(
              currentUser.getBusinessId(),
              request.name(),
              request.phone(),
              request.creditLimit()
      );

      Client savedClient = clientRepository.save(client);
      AuditUser creator = findAuditUserById(currentUser.getUserId());

      log.info("Cliente criado com sucesso: {}", savedClient.getId());
      return clientMapper.toDetailResponse(savedClient, creator, creator);
   }

   @Transactional
   public ClientDetailResponse update(UUID clientId, ClientUpdateRequest request) {
      log.info("Tentativa de atualizar cliente");

      String normalizedDocument = normalizeDocument(request.document());
      validateDocumentUnique(clientId, normalizedDocument);
      Client client = findClientOrThrow(clientId);

      client.updatePartialData(
              request.name(),
              request.phone(),
              request.email(),
              request.address(),
              request.cep(),
              normalizedDocument,
              request.note()
      );

      Client updatedClient = clientRepository.saveAndFlush(client);

      // retorna quem criou e quem atualizou
      AuditUser creator = findAuditUserById(updatedClient.getCreatedBy());
      AuditUser updater = findAuditUserById(updatedClient.getUpdatedBy());

      log.info("Cliente atualizado com sucesso: {}", updatedClient.getId());
      return clientMapper.toDetailResponse(updatedClient, creator, updater);
   }

   @Transactional
   public ClientStatusResponse deactivate(UUID clientId) {
      log.info("Tentativa de desativar cliente");
      if (!currentUser.isAdmin()) {
         log.warn("Usuario sem permissao para desativar cliente");
         throw new AccessDeniedException("Usuario sem permissao para desativar cliente");
      }
      Client client = findClientOrThrow(clientId);
      client.deactivate();
      Client updatedClient = clientRepository.saveAndFlush(client);

      log.info("Cliente desativado: id={}, active={},", updatedClient.getId(), updatedClient.isActive());
      return clientMapper.toStatusResponse(updatedClient);
   }

   @Transactional
   public ClientStatusResponse activate(UUID clientId) {
      log.info("Tentativa de ativar cliente");
      if (!currentUser.isAdmin()) {
         log.warn("Usuario sem permissao para ativar cliente");
         throw new AccessDeniedException("Usuario sem permissao para ativar cliente");
      }

      Client client = findClientOrThrow(clientId);

      client.activate();
      Client updatedClient = clientRepository.saveAndFlush(client);
      log.info("Cliente ativado: id={}, active={},", updatedClient.getId(), updatedClient.isActive());
      return clientMapper.toStatusResponse(updatedClient);
   }

   @Transactional(readOnly = true)
   public ClientDetailResponse findClientById(UUID clientId) {
      log.info("Tentativa de consultar cliente por id: {}", clientId);
      Client client = findClientOrThrow(clientId);
      AuditUser creator = findAuditUserById(client.getCreatedBy());
      AuditUser updater = findAuditUserById(client.getUpdatedBy());

      log.info("Cliente consultado com sucesso: {}", client.getId());
      return clientMapper.toDetailResponse(client, creator, updater);
   }

   @Transactional(readOnly = true)
   public Page<ClientSummaryResponse> findAllClients(ClientFilterRequest request, Pageable pageable) {
      log.info("Consulta de clientes com filtros opcionais");

      UUID businessId = currentUser.getBusinessId();
      Boolean active = currentUser.isAdmin() ? request.active() : Boolean.TRUE; // employee so busca por ativo

      Specification<Client> spec = Specification
              .where(ClientSpecs.businessId(businessId))
              .and(ClientSpecs.nameContains(request.name()))
              .and(ClientSpecs.phoneContains(request.phone()))
              .and(ClientSpecs.active(active)
              );

      Page<Client> page = clientRepository.findAll(spec, pageable);
      return page.map(clientMapper::toSummaryResponse);
   }

   @Transactional
   public ClientCreditLimitResponse updateCreditLimit(UUID clientId, ClientCreditLimitRequest request) {
      log.info("Tentativa de alterar o limite de credito: clientId={}", clientId);
      if (!currentUser.isAdmin()) {
         log.warn("Usuario sem permissao para alterar limite de credito");
         throw new AccessDeniedException("Usuário não tem permissão para essa ação");
      }
      Client client = findClientOrThrow(clientId);
      BigDecimal oldLimit = client.getCreditLimit();

      client.updateCreditLimit(request.creditLimit());
      Client updatedClient = clientRepository.saveAndFlush(client);
      log.info("Limite de fiado alterado: clientId={}, de={} para={}",
              updatedClient.getId(), oldLimit, updatedClient.getCreditLimit());

      AuditUser updater = findAuditUserById(updatedClient.getUpdatedBy());
      return clientMapper.toCreditLimitResponse(updatedClient, updater);
   }

   private String normalizeDocument(String document) {
      if (document == null || document.isBlank()) {
         return null;
      }
      return Client.validateDocument(document); // valida formato e limpa máscara
   }

   private void validateDocumentUnique(UUID clientId, String normalizedDocument) {
      if (normalizedDocument == null) return;
      UUID businessId = currentUser.getBusinessId();
      if (clientRepository.existsByDocumentAndBusinessIdAndIdNot(normalizedDocument, businessId, clientId)) {
         log.warn("Documento ja cadastrado no sistema");
         throw new BusinessException("Documento já cadastrado no sistema");
      }
   }

   private AuditUser findAuditUserById(UUID userId) {
      if (userId == null) return null;
      if (userId.equals(currentUser.getUserId())) {
         return new AuditUser(userId, currentUser.getRole());
      }
      return userRepository.findByIdAndBusinessId(userId, currentUser.getBusinessId())
              .map(clientMapper::toAuditUser)
              .orElse(null);
   }

   private Client findClientOrThrow(UUID clientId) {
      return clientRepository.findByIdAndBusinessId(clientId, currentUser.getBusinessId())
              .orElseThrow(() -> {
                 log.warn("Cliente não encontrado com id={}", clientId);
                 return new ResourceNotFoundException("Cliente não encontrado");
              });
   }

}
