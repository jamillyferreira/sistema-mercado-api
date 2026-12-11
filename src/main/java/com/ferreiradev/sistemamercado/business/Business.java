package com.ferreiradev.sistemamercado.business;

import com.ferreiradev.sistemamercado.common.audit.BaseAudit;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "business")
public class Business extends BaseAudit {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID id;

   @Column(length = 150)
   private String name;

   @Column(name = "business_type", nullable = false, length = 100)
   private String businessType;

   @Size(max = 100)
   private String city;

   @Size(max = 2)
   private String state;

   @Size(max = 255)
   private String address;

   @Size(max = 20)
   private String phone;

   @Size(max = 14)
   private String cnpj;

   @Column(nullable = false)
   private boolean active = true;

   public static Business create(String businessType) {
      validateBusinessType(businessType);
      Business newBusiness = new Business();
      newBusiness.businessType = businessType.trim();
      newBusiness.active = true;
      return newBusiness;
   }

   public void updatePartialData(String name, String businessType, String city, String state, String address,
                                 String phone, String cnpj) {

      if (name != null && !name.isBlank()) this.name = name.trim();

      if (businessType != null && !businessType.isBlank()) {
         this.businessType = businessType.trim();
      }
      if (city != null) {
         this.city = city.isBlank() ? null : city.trim();
      }
      if (state != null) {
         this.state = state.isBlank() ? null : validateState(state);
      }
      if (address != null) {
         this.address = address.isBlank() ? null : address.trim();
      }
      if (phone != null) {
         this.phone = phone.isBlank() ? null : validatePhone(phone);
      }
      if (cnpj != null) {
         this.cnpj = cnpj.isBlank() ? null : validateCnpj(cnpj);
      }
   }

   private static void validateBusinessType(String businessType) {
      if (businessType == null || businessType.isBlank()) {
         throw new BusinessException("Tipo de negócio é obrigatório");
      }
   }

   private static String validatePhone(String phone) {
      String digits = phone.replaceAll("\\D", "");
      if (!digits.matches("^[0-9]{10,11}$")) {
         throw new BusinessException("Telefone inválido");
      }
      return digits;
   }

   private static String validateCnpj(String cnpj) {
      String digits = cnpj.replaceAll("\\D", "");
      if (!digits.matches("^[0-9]{14}$")) {
         throw new BusinessException("CNPJ inválido");
      }
      return digits;
   }

   private static String validateState(String state) {
      String normalized = state.trim().toUpperCase();
      if (!normalized.matches("^[A-Z]{2}$")) {
         throw new BusinessException("Estado inválido");
      }
      return normalized;
   }

   @Override
   public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      Business business = (Business) o;
      return Objects.equals(id, business.id);
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(id);
   }
}
