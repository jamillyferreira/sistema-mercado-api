package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.user.enums.Role;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class UserSpecs {
   private UserSpecs() {
   }

   public static Specification<User> businessId(UUID businessId) {
      return ((root, query, criteriaBuilder) -> {
         if (businessId == null) {
            return null;
         }
         return criteriaBuilder.equal(root.get("businessId"), businessId);
      });
   }

   public static Specification<User> role(Role role) {
      return ((root, query, cb) -> cb.equal(root.get("role"), role));
   }

   public static Specification<User> nameContains(String name) {
      return ((root, query, cb) -> {
         if (name == null || name.isBlank()) {
            return null;
         }
         return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
      });
   }

   public static Specification<User> usernameContains(String username) {
      return ((root, query, cb) -> {
         if (username == null || username.isBlank()) {
            return null;
         }
         return cb.like(cb.lower(root.get("username")), "%" + username.toLowerCase() + "%");
      });
   }

   public static Specification<User> active(Boolean active) {
      return ((root, query, cb) -> {
         if (active == null) {
            return null;
         }
         return cb.equal(root.get("active"), active);
      });
   }

}
