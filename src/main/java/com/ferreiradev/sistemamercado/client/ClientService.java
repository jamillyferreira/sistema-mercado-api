package com.ferreiradev.sistemamercado.client;

import com.ferreiradev.sistemamercado.client.dto.*;
import com.ferreiradev.sistemamercado.client.mapper.ClientMapper;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
      ClientDetailResponse.AuditUser creator = findAuditUserById(currentUser.getUserId());

      log.info("Cliente criado com sucesso: {}", savedClient.getId());
      return clientMapper.toDetailResponse(savedClient, creator, creator);
   }

   @Transactional
   public ClientDetailResponse update(UUID id, ClientUpdateRequest request) {
      log.info("Tentativa de atualizar cliente");
      Client client = clientRepository.findByIdAndBusinessId(id, currentUser.getBusinessId())
              .orElseThrow(() -> {
                 log.warn("Cliente nao encontrado com id: {}", id);
                 return new BusinessException("Cliente não encontrado");
              });

      client.updatePartialData(
              request.name(),
              request.phone(),
              request.email(),
              request.address(),
              request.cep(),
              request.document(),
              request.note()
      );
      Client updatedClient = clientRepository.saveAndFlush(client);

      // retorna quem criou e quem atualizou
      ClientDetailResponse.AuditUser creator = findAuditUserById(updatedClient.getCreatedBy());
      ClientDetailResponse.AuditUser updater = findAuditUserById(updatedClient.getUpdatedBy());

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
      ClientDetailResponse.AuditUser creator = findAuditUserById(client.getCreatedBy());
      ClientDetailResponse.AuditUser updater = findAuditUserById(client.getUpdatedBy());

      log.info("Cliente consultado com sucesso: {}", client.getId());
      return clientMapper.toDetailResponse(client, creator, updater);
   }

   private ClientDetailResponse.AuditUser findAuditUserById(UUID userId) {
      if (userId == null) return null;
      if (userId.equals(currentUser.getUserId())) {
         return new ClientDetailResponse.AuditUser(
                 userId.toString(), currentUser.getRole().name()
         );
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

   // todo: implementar metodo de alterar limite de fiado do cliente, apenas admin pode alterar
   // todo: implementar metodo de buscar clientes por filtros (nome, email, telefone, documento, ativo/inativo)
}
