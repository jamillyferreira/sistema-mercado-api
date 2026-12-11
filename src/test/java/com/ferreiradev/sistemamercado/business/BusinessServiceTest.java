package com.ferreiradev.sistemamercado.business;

import com.ferreiradev.sistemamercado.business.dto.BusinessResponse;
import com.ferreiradev.sistemamercado.business.dto.BusinessUpdateRequest;
import com.ferreiradev.sistemamercado.business.mapper.BusinessMapper;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessServiceTest {

   @Mock
   private BusinessRepository businessRepository;

   @Mock
   private CurrentUser currentUser;

   @Mock
   private BusinessMapper businessMapper;

   @InjectMocks
   private BusinessService businessService;


   @Test
   void updateBusiness_DeveAtualizarDadosDoNegocioComSucesso() {
      UUID businessId = UUID.randomUUID();
      Business business = new Business();
      BusinessResponse response = mock(BusinessResponse.class);

      BusinessUpdateRequest request = BusinessUpdateRequest.builder()
              .name("Mercado Central")
              .businessType("SUPERMARKET")
              .city("Manaus")
              .state("AM")
              .address("Rua A, 123")
              .phone("92999999999")
              .cnpj("12345678000199")
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessRepository.findById(businessId)).thenReturn(Optional.of(business));
      when(businessRepository.saveAndFlush(business)).thenReturn(business);
      when(businessMapper.toResponse(business)).thenReturn(response);

      BusinessResponse result = businessService.updateBusiness(request);
      assertThat(result).isSameAs(response);

      verify(currentUser).getBusinessId();
      verify(businessRepository).findById(businessId);
      verify(businessRepository).saveAndFlush(business);
      verify(businessMapper).toResponse(business);

   }

   @Test
   void updateBusiness_DeveAtualizarDadosDoNegocioComCamposOpcionais() {
      UUID businessId = UUID.randomUUID();
      Business business = new Business();
      BusinessResponse response = mock(BusinessResponse.class);

      BusinessUpdateRequest request = BusinessUpdateRequest.builder()
              .name("Mercado Central")
              .businessType("SUPERMARKET")
              .phone("92999999999")
              .cnpj("12345678000199")
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessRepository.findById(businessId)).thenReturn(Optional.of(business));
      when(businessRepository.saveAndFlush(business)).thenReturn(business);
      when(businessMapper.toResponse(business)).thenReturn(response);

      BusinessResponse result = businessService.updateBusiness(request);
      assertThat(result).isSameAs(response);

      verify(currentUser).getBusinessId();
      verify(businessRepository).findById(businessId);
      verify(businessRepository).saveAndFlush(business);
      verify(businessMapper).toResponse(business);

   }

   @Test
   void updateBusiness_DeveLancarExcecao_QuandoNegocioEnexistente() {
      UUID businessId = UUID.randomUUID();
      BusinessUpdateRequest request = BusinessUpdateRequest.builder()
              .name("Mercado Central")
              .businessType("SUPERMARKET")
              .city("Manaus")
              .state("AM")
              .address("Rua A, 123")
              .phone("92999999999")
              .cnpj("12345678000199")
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessRepository.findById(businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> businessService.updateBusiness(request))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Negócio não encontrado");

      verify(businessRepository, never()).saveAndFlush(any());
      verify(businessMapper, never()).toResponse(any());

   }

   @Test
   void findCurrentBusiness_DeveRetornarNegocioComSucesso() {
      UUID businessId = UUID.randomUUID();
      Business business = new Business();
      BusinessResponse response = mock(BusinessResponse.class);

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessRepository.findById(businessId)).thenReturn(Optional.of(business));
      when(businessMapper.toResponse(business)).thenReturn(response);

      BusinessResponse result = businessService.findCurrentBusiness();
      assertThat(result).isSameAs(response);

      verify(currentUser).getBusinessId();
      verify(businessRepository).findById(businessId);
      verify(businessMapper).toResponse(business);
      verify(businessRepository, never()).saveAndFlush(any());
   }

   @Test
   void findCurrentBusiness_DeveLancarExcecao_QuandoNenhumBusinessExistir() {
      UUID businessId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(businessRepository.findById(businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> businessService.findCurrentBusiness())
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Negócio não encontrado");

      verify(businessMapper, never()).toResponse(any());

   }
}