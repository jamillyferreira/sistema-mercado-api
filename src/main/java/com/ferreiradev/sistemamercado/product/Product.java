package com.ferreiradev.sistemamercado.product;

import com.ferreiradev.sistemamercado.category.Category;
import com.ferreiradev.sistemamercado.common.audit.BaseAudit;
import com.ferreiradev.sistemamercado.common.exception.BusinessException;
import com.ferreiradev.sistemamercado.product.enums.UnitType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "products")
public class Product extends BaseAudit {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID id;

   // usado somente para filtrar
   @Column(name = "business_id", nullable = false, updatable = false)
   private UUID businessId;

   @Column(name = "internal_code", length = 50)
   private String internalCode;

   @Column(nullable = false, length = 150)
   private String name;

   // lazy pq so vai mostrar categoria se fizer consulta
   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "category_id", nullable = false)
   private Category category;

   @Enumerated(EnumType.STRING)
   @Column(nullable = false, length = 10)
   private UnitType unit = UnitType.UN;

   @Column(nullable = false, precision = 10, scale = 2)
   private BigDecimal price;

   @Column(name = "cost_price", precision = 10, scale = 2)
   private BigDecimal costPrice; // null = custo não configurado

   @Column(nullable = false)
   private int stock = 0;

   @Column(name = "stock_minimum")
   private Integer stockMinimum; // null = mínimo não configurado

   @Column(nullable = false)
   private boolean active = true;

   @Version
   @Column(nullable = false)
   private Long version;

   @Builder
   private Product(UUID businessId, String internalCode, String name, Category category,
                   UnitType unit, BigDecimal price, BigDecimal costPrice, Integer stockMinimum) {

      if (businessId == null) throw new BusinessException("Negócio é obrigatório");
      if (category == null) throw new BusinessException("Categoria é obrigatória");
      validateName(name);
      validatePrice(price);
      validateCostPrice(costPrice);
      validateStockMinimum(stockMinimum);

      this.businessId = businessId;
      this.internalCode = internalCode;
      this.name = name.trim();
      this.category = category;
      this.price = price;
      this.stock = 0;
      this.costPrice = costPrice;
      this.unit = unit != null ? unit : UnitType.UN;
      this.stockMinimum = stockMinimum;
      this.active = true;
   }

   // metodo de dominio para atualizar objeto
   public void update(String name,
                      BigDecimal price,
                      BigDecimal costPrice,
                      Category category,
                      String internalCode,
                      UnitType unit,
                      Integer stockMinimum) {

      // valida o que foi enviado
      if (name != null) validateName(name);
      if (price != null) validatePrice(price);
      if (costPrice != null) validateCostPrice(costPrice);
      if (stockMinimum != null) validateStockMinimum(stockMinimum);

      // aplica somente o que foi enviado
      if (name != null) this.name = name.trim();
      if (price != null) this.price = price;
      if (costPrice != null) this.costPrice = costPrice;
      if (category != null) this.category = category;
      if (internalCode != null) this.internalCode = internalCode;
      if (unit != null) this.unit = unit;
      if (stockMinimum != null) this.stockMinimum = stockMinimum;
   }

   // metodo de dominio para alterar preço
   public void changePrice(BigDecimal newPrice) {
      validatePrice(newPrice);
      this.price = newPrice;
   }

   // metodo de dominio para ativar/desativar obejto
   public void deactivate() {
      this.active = false;
   }

   public void activate() {
      this.active = true;
   }

   // Metodos de utilitarios para validar campos
   private static void validateName(String name) {
      if (name == null || name.isBlank()) {
         throw new BusinessException("Nome do produto é obrigatório");
      }
   }

   private static void validatePrice(BigDecimal price) {
      if (price == null || price.signum() <= 0) {
         throw new BusinessException("Preço deve ser maior que zero");
      }
   }

   private static void validateStockMinimum(Integer stockMinimum) {
      if (stockMinimum != null && stockMinimum < 0) {
         throw new BusinessException("Estoque mínimo não pode ser negativo");
      }
   }

   private static void validateCostPrice(BigDecimal costPrice) {
      if (costPrice != null && costPrice.signum() < 0) {
         throw new BusinessException("Custo não pode ser negativo");
      }
   }

   @Override
   public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      Product product = (Product) o;
      return Objects.equals(id, product.id);
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(id);
   }
}
