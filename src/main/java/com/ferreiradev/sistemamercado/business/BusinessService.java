package com.ferreiradev.sistemamercado.business;

import com.ferreiradev.sistemamercado.business.dto.BusinessResponse;
import com.ferreiradev.sistemamercado.business.dto.BusinessUpdateRequest;
import com.ferreiradev.sistemamercado.business.mapper.BusinessMapper;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessService {
   private final BusinessRepository repository;
   private final CurrentUser currentUser;
   private final BusinessMapper mapper;

   @Transactional
   public BusinessResponse updateBusiness(BusinessUpdateRequest request) {
      log.info("Atualizando dados do negócio");
      Business business = findCurrentBusinessOrThrow();
      business.updatePartialData(
              request.name(),
              request.businessType(),
              request.city(),
              request.state(),
              request.address(),
              request.phone(),
              request.cnpj()
      );
      Business updatedBusiness = repository.saveAndFlush(business);
      log.info("Negócio atualizado com sucesso: id={}", updatedBusiness.getId());
      return mapper.toResponse(updatedBusiness);
   }

   @Transactional(readOnly = true)
   public BusinessResponse findCurrentBusiness() {
      Business business = findCurrentBusinessOrThrow();
      return mapper.toResponse(business);

   }

   private Business findCurrentBusinessOrThrow() {
      UUID businessId = currentUser.getBusinessId();
      return repository.findById(businessId)
              .orElseThrow(() -> {
                 log.warn("Negócio não encontrado com id={}", businessId);
                 return new ResourceNotFoundException("Negócio não encontrado");
              });
   }
}
