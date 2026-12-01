package com.ferreiradev.sistemamercado.product.mapper;

import com.ferreiradev.sistemamercado.product.Product;
import com.ferreiradev.sistemamercado.product.dto.ProductResponse;
import com.ferreiradev.sistemamercado.product.dto.ProductStatusResponse;
import com.ferreiradev.sistemamercado.product.dto.ProductSummaryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {
   @Mapping(source = "category.id", target = "categoryId")
   @Mapping(source = "category.name", target = "categoryName")
   ProductResponse toResponse(Product product);

   ProductStatusResponse toStatusResponse(Product product);

   @Mapping(source = "category.name", target = "categoryName")
   ProductSummaryResponse toSummaryResponse(Product product);
}
