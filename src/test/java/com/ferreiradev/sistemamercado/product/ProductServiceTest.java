package com.ferreiradev.sistemamercado.product;

import com.ferreiradev.sistemamercado.category.Category;
import com.ferreiradev.sistemamercado.category.CategoryRepository;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.product.dto.ProductRequest;
import com.ferreiradev.sistemamercado.product.dto.ProductResponse;
import com.ferreiradev.sistemamercado.product.enums.UnitType;
import com.ferreiradev.sistemamercado.product.mapper.ProductMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class ProductServiceTest {
   @Mock
   private ProductRepository productRepository;

   @Mock
   private CategoryRepository categoryRepository;

   @Mock
   private ProductMapper mapper;

   @Mock
   private CurrentUser currentUser;

   @InjectMocks
   private ProductService productService;

   @Test
   void create_DeveCriarProduto_ComSucesso() {
      UUID businessId = UUID.randomUUID();
      UUID categoryId = UUID.randomUUID();
      UUID productId = UUID.randomUUID();
      BigDecimal price = new BigDecimal("7.50");
      BigDecimal costPrice = new BigDecimal("2.50");

      var request = ProductRequest.builder()
              .internalCode(null)
              .name("Arroz")
              .categoryId(categoryId)
              .price(price)
              .costPrice(costPrice)
              .unit(null)
              .stockMinimum(null)
              .build();

      var response = ProductResponse.builder()
              .id(productId)
              .internalCode(null)
              .name("Arroz")
              .categoryId(categoryId)
              .categoryName("Grãos")
              .price(price)
              .costPrice(costPrice)
              .unit(UnitType.UN)
              .stock(0)
              .stockMinimum(null)
              .active(true)
              .createdAt(Instant.now())
              .build();

      Category category = mock(Category.class);
      when(category.getName()).thenReturn("Grãos");

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(categoryRepository.findByIdAndBusinessId(categoryId, businessId)).thenReturn(Optional.of(category));
      when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
      when(mapper.toResponse(any(Product.class))).thenReturn(response);

      ProductResponse result = productService.create(request);
      assertThat(result).isEqualTo(response);

      // verifica o objeto capturado
      ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
      verify(productRepository).save(captor.capture());
      Product savedProduct = captor.getValue();

      assertThat(savedProduct.getName()).isEqualTo("Arroz");
      assertThat(savedProduct.getBusinessId()).isEqualTo(businessId);
      assertThat(savedProduct.getCategory()).isEqualTo(category);
      assertThat(savedProduct.getPrice()).isEqualByComparingTo(price);
      assertThat(savedProduct.getCostPrice()).isEqualByComparingTo(costPrice);
      assertThat(savedProduct.getUnit()).isEqualTo(UnitType.UN);
      assertThat(savedProduct.getStock()).isEqualTo(0);
      assertThat(savedProduct.getStockMinimum()).isNull();
      assertThat(savedProduct.isActive()).isTrue();

   }

   @Test
   void create_CategoriaNaoEncontrada_DeveLancarExcecao() {
      UUID businessId = UUID.randomUUID();
      UUID categoryId = UUID.randomUUID();
      BigDecimal price = new BigDecimal("7.50");
      BigDecimal costPrice = new BigDecimal("2.50");

      var request = ProductRequest.builder()
              .internalCode(null)
              .name("Arroz")
              .categoryId(categoryId)
              .price(price)
              .costPrice(costPrice)
              .unit(null)
              .stockMinimum(null)
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(categoryRepository.findByIdAndBusinessId(categoryId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> productService.create(request))
              .isInstanceOf(BusinessException.class)
              .hasMessage("Categoria não encontrada");

      verifyNoInteractions(mapper);
      verify(productRepository, never()).save(any(Product.class));
   }

}