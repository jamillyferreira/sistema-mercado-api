package com.ferreiradev.sistemamercado.product;


import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class ProductSpecs {

   private ProductSpecs() {
   }

   public static Specification<Product> businessId(UUID businessId) {
      return ((root, query, criteriaBuilder) -> {
         if (businessId == null) {
            return null;
         }
         return criteriaBuilder.equal(root.get("businessId"), businessId);
      });
   }

   public static Specification<Product> nameContains(String name) {
      return ((root, query, cb) -> {
         if (name == null || name.isBlank()) {
            return null;
         }
         return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
      });
   }

   public static Specification<Product> categoryId(UUID categoryId) {
      return ((root, query, cb) -> {
         if (categoryId == null) {
            return null;
         }
         return cb.equal(root.get("category").get("id"), categoryId);
      });
   }

   public static Specification<Product> active(Boolean active) {
      return ((root, query, cb) -> {
         if (active == null) {
            return null;
         }
         return cb.equal(root.get("active"), active);
      });
   }
}
