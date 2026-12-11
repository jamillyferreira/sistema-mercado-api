package com.ferreiradev.sistemamercado.product;

import com.ferreiradev.sistemamercado.category.Category;
import com.ferreiradev.sistemamercado.category.CategoryRepository;
import com.ferreiradev.sistemamercado.common.exception.ResourceNotFoundException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.product.dto.*;
import com.ferreiradev.sistemamercado.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ProductService {
   private final ProductRepository productRepository;
   private final CategoryRepository categoryRepository;
   private final CurrentUser currentUser;
   private final ProductMapper mapper;

   // Somente admin cria produto
   @Transactional
   public ProductResponse create(ProductRequest request) {
      log.info("Tentativa de criar produto");

      UUID businessId = currentUser.getBusinessId();
      Category category = findCategoryOrThrow(request.categoryId());

      Product product = Product.builder()
              .businessId(businessId)
              .internalCode(request.internalCode())
              .name(request.name())
              .category(category)
              .unit(request.unit())
              .price(request.price())
              .costPrice(request.costPrice())
              .stockMinimum(request.stockMinimum())
              .build();

      Product savedProduct = productRepository.save(product);
      log.info("Produto criado com sucesso: id={}, nome={}, categoria={}",
              savedProduct.getId(), savedProduct.getName(), savedProduct.getCategory().getName());
      return mapper.toResponse(savedProduct);
   }

   @Transactional
   public ProductResponse update(UUID productId, ProductUpdateRequest request) {
      log.info("Tentativa de atualizar produto");
      // verifica se produto existe
      Product product = findProductOrThrow(productId);

      // só busca a categoria se ela foi enviada
      Category category = request.categoryId() != null ? findCategoryOrThrow(request.categoryId()) : null;

      // atualiza o objeto e salva
      product.update(
              request.name(),
              request.price(),
              request.costPrice(),
              category,
              request.internalCode(),
              request.unit(),
              request.stockMinimum()
      );

      Product updatedProduct = productRepository.saveAndFlush(product);
      log.info("Produto atualizado com sucesso: id={}, name={}", updatedProduct.getId(), updatedProduct.getName());
      return mapper.toResponse(updatedProduct);
   }

   @Transactional
   public ProductStatusResponse deactivate(UUID productId) {
      log.info("Tentativa de desativar produto: id={}", productId);
      Product product = findProductOrThrow(productId);
      product.deactivate();
      Product deactivatedProduct = productRepository.saveAndFlush(product);
      log.info("Produto desativado: id={}, active={}, businessId={}",
              deactivatedProduct.getId(), deactivatedProduct.isActive(), deactivatedProduct.getBusinessId());
      return mapper.toStatusResponse(deactivatedProduct);
   }

   @Transactional
   public ProductStatusResponse activate(UUID productId) {
      log.info("Tentativa de ativar produto: id={}", productId);
      Product product = findProductOrThrow(productId);
      product.activate();
      Product activatedProduct = productRepository.saveAndFlush(product);
      log.info("Produto ativado: id={}, active={}, businessId={}",
              activatedProduct.getId(), activatedProduct.isActive(), activatedProduct.getBusinessId());
      return mapper.toStatusResponse(activatedProduct);
   }

   @Transactional(readOnly = true)
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public Page<ProductSummaryResponse> findAll(ProductFilterRequest filterRequest, Pageable pageable) {
      log.info("Consulta de produtos: filtro={}", filterRequest);

      UUID businessId = currentUser.getBusinessId();
      Boolean active = currentUser.isAdmin() ? filterRequest.active() : Boolean.TRUE;

      Specification<Product> spec = Specification
              .where(ProductSpecs.businessId(businessId))
              .and(ProductSpecs.nameContains(filterRequest.name()))
              .and(ProductSpecs.categoryId(filterRequest.categoryId()))
              .and(ProductSpecs.active(active));

      return productRepository.findAll(spec, pageable).map(mapper::toSummaryResponse);
   }

   @Transactional(readOnly = true)
   @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
   public ProductResponse findById(UUID productId) {
      Product product = findProductOrThrow(productId);
      if (!currentUser.isAdmin() && !product.isActive()) {
         throw new ResourceNotFoundException("Produto não encontrado");
      }
      return mapper.toResponse(product);
   }

   private Category findCategoryOrThrow(UUID categoryId) {
      UUID businessId = currentUser.getBusinessId();
      return categoryRepository.findByIdAndBusinessId(categoryId, businessId)
              .orElseThrow(() -> {
                 log.warn("Categoria não encontrada com id={}", categoryId);
                 return new ResourceNotFoundException("Categoria não encontrada");
              });
   }

   private Product findProductOrThrow(UUID productId) {
      UUID businessId = currentUser.getBusinessId();
      return productRepository.findByIdAndBusinessId(productId, businessId)
              .orElseThrow(() -> {
                 log.warn("Produto não encontrado com id={}", productId);
                 return new ResourceNotFoundException("Produto não encontrado");
              });
   }

}
