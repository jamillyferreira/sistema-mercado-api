package com.ferreiradev.sistemamercado.user;

import com.ferreiradev.sistemamercado.common.audit.BaseAudit;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.common.exception.InvalidEmailException;
import com.ferreiradev.sistemamercado.user.enums.Role;
import com.ferreiradev.sistemamercado.common.exception.InvalidUsernameException;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Objects;
import java.util.UUID;

@Entity
@Getter
@Table(name = "users")
public class User extends BaseAudit {
   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID id;

   @Column(name = "business_id", nullable = false, updatable = false)
   private UUID businessId;

   @NotBlank
   @Column(nullable = false, length = 150)
   private String name;

   @Column(length = 50)
   private String username;

   @Email
   @Column(length = 150)
   private String email;

   @NotBlank
   @Column(name = "password_hash", nullable = false)
   private String passwordHash;

   @Column(length = 20)
   private String phone;

   @NotNull
   @Enumerated(EnumType.STRING)
   @Column(nullable = false)
   private Role role;

   @Column(nullable = false)
   private boolean active;

   @Version
   @Column(nullable = false)
   private Long version;

   // Construtor privado
   protected User() {
   }

   // Um factory para criar um admin
   public static User createAdmin(String name, String email, String passwordHash, UUID businessId) {
      String validEmail = validateEmail(email);
      validatePasswordHash(passwordHash);

      User user = new User();
      user.name = validateName(name);
      user.email = validEmail;
      user.passwordHash = passwordHash; // sempre armazena HASH, nunca texto puro
      user.businessId = businessId;
      user.role = Role.ADMIN;
      user.active = true;
      return user;
   }

   public static User createEmployee(String name, String username, String passwordHash, UUID businessId) {
      String validUsername = validateUsername(username);
      validatePasswordHash(passwordHash);

      User user = new User();
      user.name = validateName(name);
      user.username = validUsername;
      user.passwordHash = passwordHash;
      user.role = Role.EMPLOYEE;
      user.businessId = businessId;
      user.active = true;
      return user;
   }

   // Metodo de dominio que altera dados exclusivo do employee
   public void updateEmployeeData(String newName, String newUsername, String newPhone) {
      if (newName != null && !newName.isBlank()) this.name = newName.trim();
      if (newUsername != null && !newUsername.isBlank()) this.username = validateUsername(newUsername);
      if (newPhone != null) this.phone = newPhone.isBlank() ? null : validatePhone(newPhone);
   }


   // Metodo de dominio que altera dados exclusivo do admin
   public void updateAdminData(String newName, String newUsername, String newEmail, String newPhone) {
      if (newName != null && !newName.isBlank()) this.name = newName.trim();
      if (newUsername != null) {  // null = não mexe
         this.username = newUsername.isBlank() ? null : validateUsername(newUsername);
      }
      if (newEmail != null && !newEmail.isBlank()) this.email = validateEmail(newEmail);
      if (newPhone != null) {
         this.phone = newPhone.isBlank() ? null : validatePhone(newPhone);
      }
   }

   public void deactivate() {
      this.active = false;
   }

   public void activate() {
      this.active = true;
   }

   private static String validateName(String name) {
      if (name == null || name.isBlank()) {
         throw new BusinessException("Nome é obrigatório");
      }
      return name.trim();
   }

   // metodos de dominio de validacao
   private static String validateEmail(String email) {
      if (email == null || email.isBlank()) {
         throw new BusinessException("E-mail é obrigatório");
      }

      String normalizedEmail = email.trim().toLowerCase();
      if (!normalizedEmail.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
         throw new BusinessException("E-mail inválido");
      }
      return normalizedEmail;
   }

   private static String validateUsername(String username) {
      if (username == null || username.isBlank()) {
         throw new BusinessException("Username é obrigatório");
      }
      String normalized = username.trim();
      if (!normalized.matches("^[a-zA-Z0-9._-]{3,50}$")) {
         throw new BusinessException("Username é inválido");
      }
      return normalized;
   }

   private static void validatePasswordHash(String passwordHash) {
      if (passwordHash == null || passwordHash.isBlank()) {
         throw new BusinessException("Senha é obrigatória");
      }
   }

   private static String validatePhone(String phone) {
      String digits = phone.replaceAll("\\D", "");
      if (!digits.matches("^[0-9]{10,11}$")) {
         throw new BusinessException("Telefone inválido");
      }
      return digits;
   }

   @Override

   public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      User user = (User) o;
      return Objects.equals(id, user.id);
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(id);
   }
}
