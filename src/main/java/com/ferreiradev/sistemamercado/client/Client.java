package com.ferreiradev.sistemamercado.client;

import com.ferreiradev.sistemamercado.common.audit.BaseAudit;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;

@Entity
@DynamicUpdate
@Getter
@Table(name = "clients")
public class Client extends BaseAudit {
   private static final BigDecimal DEFAULT_CREDIT_LIMIT = new BigDecimal("0.00");

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID id;

   @Column(name = "business_id", nullable = false, updatable = false)
   private UUID businessId;

   @Column(nullable = false, length = 150)
   private String name;

   @Column(nullable = false, length = 11)
   private String phone;

   @Column(length = 150)
   private String email;

   private String address;

   @Column(length = 8)
   private String cep;

   @Column(length = 14)
   private String document;

   @Column(length = 500)
   private String note;

   @Column(name = "credit_limit", nullable = false, precision = 10, scale = 2)
   private BigDecimal creditLimit;

   @Column(nullable = false)
   private boolean active;

   @Version
   @Column(nullable = false)
   private Long version;

   protected Client() {
   }

   // cadastro rápido -> nome e telefone obrigatórios; limite de fiado opcional (começa com 0)
   public static Client createClient(UUID businessId, String name, String phone, BigDecimal creditLimit) {
      if (businessId == null) throw new BusinessException("O negócio do cliente é obrigatório");
      Client client = new Client();
      client.name = validateName(name);
      client.phone = validatePhone(phone);
      client.creditLimit = validateCreditLimit(creditLimit);
      client.businessId = businessId;
      client.active = true;
      return client;
   }

   // atualizacao de dados do cliente
   // Nome e contato sao obrigatorios, restante opcionais mas validados se forem informados
   // document unico por mercado
   public void updatePartialData(String name, String phone, String email, String address,
                                 String cep, String document, String note) {

      if (name != null) this.name = validateName(name);
      if (phone != null) this.phone = validatePhone(phone);

      if (email != null) {
         this.email = email.isBlank() ? null : email.trim();
      }
      if (address != null) {
         this.address = address.isBlank() ? null : address.trim();
      }
      if (cep != null) {
         this.cep = cep.isBlank() ? null : validateCep(cep);
      }
      if (document != null) {
         this.document = document.isBlank() ? null : validateDocument(document);
      }
      if (note != null) {
         this.note = note.isBlank() ? null : note.trim();
      }
   }

   // metodo de dominio para alterar o limite de credito do cliente
   public void updateCreditLimit(BigDecimal creditLimit) {
      this.creditLimit = validateCreditLimit(creditLimit);
   }

   // Metodos de dominio de validacao de invariantes
   private static String validateName(String name) {
      if (name == null || name.isBlank()) {
         throw new BusinessException("Nome é obrigatório");
      }
      return name.trim();
   }

   private static String validatePhone(String phone) {
      String digits = phone.replaceAll("\\D", "");
      if (!digits.matches("^[0-9]{10,11}$")) {
         throw new BusinessException("Telefone inválido");
      }
      return digits;
   }


   private static BigDecimal validateCreditLimit(BigDecimal creditLimit) {
      if (creditLimit == null) return DEFAULT_CREDIT_LIMIT;
      if (creditLimit.signum() < 0) { //  nao poder ser -0,
         throw new BusinessException("Limite de fiado não pode ser negativo");
      }
      return creditLimit.setScale(2, RoundingMode.HALF_UP);
   }

   public static String validateDocument(String document) {
      String digits = document.replaceAll("\\D", "");
      if (!digits.matches("^[0-9]{11,14}$")) {
         throw new BusinessException("Documento inválido");
      }
      return digits;
   }

   private static String validateCep(String cep) {
      String digits = cep.replaceAll("\\D", "");
      if (!digits.matches("^[0-9]{8}$")) {
         throw new BusinessException("CEP inválido");
      }
      return digits;
   }

   // metodos de dominio para ativar/desativar o cliente
   public void deactivate() {
      this.active = false;
   }

   public void activate() {
      this.active = true;
   }

   @Override
   public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      Client client = (Client) o;
      return Objects.equals(id, client.id);
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(id);
   }
}
