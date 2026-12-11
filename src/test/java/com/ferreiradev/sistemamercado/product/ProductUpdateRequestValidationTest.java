package com.ferreiradev.sistemamercado.product;

import com.ferreiradev.sistemamercado.product.dto.ProductUpdateRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductUpdateRequestValidationTest {
   private static Validator validator;
   private static ValidatorFactory validatorFactory;

   @BeforeAll
   static void setUp() {
      validatorFactory = Validation.buildDefaultValidatorFactory();
      validator = validatorFactory.getValidator();
   }

   @AfterAll
   static void tearDown() {
      validatorFactory.close();
   }

   @Test
   void validate_DevePermitirAtualizacaoParcial() {
      ProductUpdateRequest request = ProductUpdateRequest.builder()
              .price(new BigDecimal("12.50"))
              .build();

      assertThat(validator.validate(request)).isEmpty();
   }

   @Test
   void validate_DeveRejeitarCamposInvalidos() {
      ProductUpdateRequest request = ProductUpdateRequest.builder()
              .name(" ")
              .price(BigDecimal.ZERO)
              .costPrice(new BigDecimal("-0.01"))
              .internalCode("x".repeat(51))
              .stockMinimum(-1)
              .build();

      assertThat(validator.validate(request)).hasSize(5);
   }
}
