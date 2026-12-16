package com.ferreiradev.sistemamercado.client;

import com.ferreiradev.sistemamercado.product.Product;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class ClientSpecs {
   private ClientSpecs() {
   }

   public static Specification<Client> businessId(UUID businessId) {
      return ((root, query, criteriaBuilder) -> {
         if (businessId == null) {
            return null;
         }
         return criteriaBuilder.equal(root.get("businessId"), businessId);
      });
   }

   public static Specification<Client> nameContains(String name) {
      return ((root, query, cb) -> {
         if (name == null || name.isBlank()) {
            return null;
         }
         return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
      });
   }

   public static Specification<Client> phoneContains(String phone) {
      return (root, query, cb) -> {
         if (phone == null || phone.isBlank()) return null;
         String digits = phone.replaceAll("\\D", "");   // remove máscara do que o usuário digitou
         if (digits.isEmpty()) return null;
         return cb.like(root.get("phone"), "%" + digits + "%");
      };
   }

   public static Specification<Client> active(Boolean active) {
      return ((root, query, cb) -> {
         if (active == null) {
            return null;
         }
         return cb.equal(root.get("active"), active);
      });
   }
}
