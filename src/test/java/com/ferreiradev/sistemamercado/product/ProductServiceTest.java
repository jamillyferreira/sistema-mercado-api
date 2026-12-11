package com.ferreiradev.sistemamercado.product;

import com.ferreiradev.sistemamercado.category.Category;
import com.ferreiradev.sistemamercado.category.CategoryRepository;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.product.dto.*;
import com.ferreiradev.sistemamercado.product.enums.UnitType;
import com.ferreiradev.sistemamercado.product.mapper.ProductMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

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
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Categoria não encontrada");

      verifyNoInteractions(mapper);
      verify(productRepository, never()).save(any(Product.class));
   }

   @Test
   void update_DeveAtualizarOsCamposPreenchidos_ComSucesso() {
      UUID businessId = UUID.randomUUID();
      UUID productId = UUID.randomUUID();
      UUID categoryId = UUID.randomUUID();

      Product product = mock(Product.class);
      Category category = mock(Category.class);
      BigDecimal price = new BigDecimal("25.90");
      BigDecimal costPrice = new BigDecimal("19.00");

      ProductUpdateRequest request = ProductUpdateRequest.builder()
              .name("Arroz")
              .price(price)
              .costPrice(costPrice)
              .categoryId(categoryId)
              .internalCode("ARR-T1-5KG")
              .unit(UnitType.UN)
              .stockMinimum(10)
              .build();

      ProductResponse response = ProductResponse.builder()
              .id(productId)
              .internalCode(request.internalCode())
              .name(request.name())
              .categoryId(categoryId)
              .categoryName("Graos")
              .price(request.price())
              .costPrice(request.costPrice())
              .unit(request.unit())
              .stock(0)
              .stockMinimum(request.stockMinimum())
              .active(true)
              .createdAt(Instant.now())
              .updatedAt(Instant.now().plusSeconds(60))
              .build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.of(product));
      when(categoryRepository.findByIdAndBusinessId(categoryId, businessId)).thenReturn(Optional.of(category));
      when(productRepository.saveAndFlush(product)).thenReturn(product);
      when(mapper.toResponse(product)).thenReturn(response);

      ProductResponse result = productService.update(productId, request);
      assertEquals(response, result);
      verify(product).update(
              request.name(),
              request.price(),
              request.costPrice(),
              category,
              request.internalCode(),
              request.unit(),
              request.stockMinimum()
      );
      verify(productRepository).saveAndFlush(product);
   }

   @Test
   void update_ProdutoNaoEncontrado_DeveLancarExcecao() {
      UUID businessId = UUID.randomUUID();
      UUID productId = UUID.randomUUID();

      var request = ProductUpdateRequest.builder().name("Arroz").build();
      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> productService.update(productId, request))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Produto não encontrado");

      verifyNoInteractions(mapper, categoryRepository);
      verify(productRepository, never()).saveAndFlush(any(Product.class));
   }

   @Test
   void update_NaoDeveBuscarCategoria_QuandoCategoryIdNulo() {
      UUID businessId = UUID.randomUUID();
      UUID productId = UUID.randomUUID();
      Product product = mock(Product.class);
      ProductUpdateRequest request = ProductUpdateRequest.builder().name("Arroz").build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.of(product));
      when(productRepository.saveAndFlush(product)).thenReturn(product);

      productService.update(productId, request);
      verifyNoInteractions(categoryRepository);
      verify(product).update(request.name(), null, null, null, null, null, null);
   }


   @Test
   void deactivate_DeveAlterarStatusDoProdutoParaDesativado() {
      UUID businessId = UUID.randomUUID();
      UUID productId = UUID.randomUUID();
      Product product = mock(Product.class);
      ProductStatusResponse response = ProductStatusResponse.builder().id(productId).build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.of(product));
      when(productRepository.saveAndFlush(product)).thenReturn(product);
      when(mapper.toStatusResponse(product)).thenReturn(response);

      ProductStatusResponse result = productService.deactivate(productId);
      assertEquals(response, result);
      verify(product).deactivate();
      verify(productRepository).saveAndFlush(product);
      verifyNoInteractions(categoryRepository);

   }


   @Test
   void activate_DeveAlterarStatusDoProdutoParaAtivado() {
      UUID businessId = UUID.randomUUID();
      UUID productId = UUID.randomUUID();
      Product product = mock(Product.class);
      ProductStatusResponse response = ProductStatusResponse.builder().id(productId).build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.of(product));
      when(productRepository.saveAndFlush(product)).thenReturn(product);
      when(mapper.toStatusResponse(product)).thenReturn(response);

      ProductStatusResponse result = productService.activate(productId);
      assertEquals(response, result);
      verify(product).activate();
      verify(productRepository).saveAndFlush(product);
      verifyNoInteractions(categoryRepository);
   }

   @Test
   void produtoNaoEncontrado_DeveLancarExcecao() {
      UUID businessId = UUID.randomUUID();
      UUID productId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> productService.deactivate(productId))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Produto não encontrado");

      verifyNoInteractions(mapper, categoryRepository);
      verify(productRepository, never()).saveAndFlush(any(Product.class));
   }

   @Test
   void findAll_DeveRetornarPaginaMapeada_QuandoAdmin() {
      UUID businessId = UUID.randomUUID();
      Pageable pageable = PageRequest.of(0, 10);
      Product product = mock(Product.class);
      ProductSummaryResponse summary = ProductSummaryResponse.builder().name("Arroz").build();
      // ajuste o construtor/builder conforme o seu ProductFilterRequest
      ProductFilterRequest filter = new ProductFilterRequest("arroz", null, true);

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(true);
      when(productRepository.findAll(ArgumentMatchers.<Specification<Product>>any(), eq(pageable)))
              .thenReturn(new PageImpl<>(List.of(product), pageable, 1));
      when(mapper.toSummaryResponse(product)).thenReturn(summary);

      Page<ProductSummaryResponse> result = productService.findAll(filter, pageable);

      assertThat(result.getContent()).containsExactly(summary);
      assertThat(result.getTotalElements()).isEqualTo(1);
      verify(productRepository).findAll(ArgumentMatchers.<Specification<Product>>any(), eq(pageable));
   }

   @Test
   void findAll_DeveRetornarPaginaVazia_QuandoNaoHaProdutos() {
      Pageable pageable = PageRequest.of(0, 10);
      ProductFilterRequest filter = new ProductFilterRequest(null, null, null);

      when(currentUser.getBusinessId()).thenReturn(UUID.randomUUID());
      when(currentUser.isAdmin()).thenReturn(true);
      when(productRepository.findAll(ArgumentMatchers.<Specification<Product>>any(), eq(pageable)))
              .thenReturn(Page.empty(pageable));

      Page<ProductSummaryResponse> result = productService.findAll(filter, pageable);

      assertThat(result.getContent()).isEmpty();
      verifyNoInteractions(mapper);
   }

   @Test
   void findById_DeveRetornarProdutoDoAdmin() {
      UUID productId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      Product product = mock(Product.class);
      ProductResponse response = ProductResponse.builder().id(productId).name("Arroz").build();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(true);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.of(product));
      when(mapper.toResponse(product)).thenReturn(response);

      assertThat(productService.findById(productId)).isEqualTo(response);
      verify(productRepository).findByIdAndBusinessId(productId, businessId);
      verify(mapper).toResponse(product);
   }

   @Test
   void findById_ProdutoInativoNaoDeveSerExibidoAoFuncionario() {
      UUID productId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();
      Product product = mock(Product.class);

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(currentUser.isAdmin()).thenReturn(false);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.of(product));
      when(product.isActive()).thenReturn(false);

      assertThatThrownBy(() -> productService.findById(productId))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Produto não encontrado");

      verifyNoInteractions(mapper);
   }

   @Test
   void findById_ProdutoNaoEncontrado_DeveLancarExcecao() {
      UUID productId = UUID.randomUUID();
      UUID businessId = UUID.randomUUID();

      when(currentUser.getBusinessId()).thenReturn(businessId);
      when(productRepository.findByIdAndBusinessId(productId, businessId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> productService.findById(productId))
              .isInstanceOf(ResourceNotFoundException.class)
              .hasMessage("Produto não encontrado");

      verifyNoInteractions(mapper);
   }

}
