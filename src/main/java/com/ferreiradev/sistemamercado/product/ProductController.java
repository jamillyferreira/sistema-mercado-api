package com.ferreiradev.sistemamercado.product;

import com.ferreiradev.sistemamercado.product.dto.ProductRequest;
import com.ferreiradev.sistemamercado.product.dto.ProductResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {
   private final ProductService productService;

   @PostMapping
   public ResponseEntity<ProductResponse> save(@RequestBody @Valid ProductRequest request) {
      ProductResponse response = productService.create(request);
      return ResponseEntity.status(HttpStatus.CREATED).body(response);
   }

}
