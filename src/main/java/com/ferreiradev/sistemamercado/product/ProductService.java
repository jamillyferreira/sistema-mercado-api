package com.ferreiradev.sistemamercado.product;

import com.ferreiradev.sistemamercado.category.Category;
import com.ferreiradev.sistemamercado.category.CategoryRepository;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.config.security.CurrentUser;
import com.ferreiradev.sistemamercado.product.dto.ProductRequest;
import com.ferreiradev.sistemamercado.product.dto.ProductResponse;
import com.ferreiradev.sistemamercado.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {
   private final ProductRepository productRepository;
   private final CategoryRepository categoryRepository;
   private final CurrentUser currentUser;
   private final ProductMapper mapper;

   @Transactional
   @PreAuthorize("hasRole('ADMIN')") // Somente admin cria produto
   public ProductResponse create(ProductRequest request) {
      log.info("Tentativa de criar produto");
      UUID businessId = currentUser.getBusinessId();
      Category category = categoryRepository.findByIdAndBusinessId(request.categoryId(), businessId)
              .orElseThrow(() -> {
                 log.warn("Categoria não encontrada com id={}", request.categoryId());
                 return new BusinessException("Categoria não encontrada");
              });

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
}
