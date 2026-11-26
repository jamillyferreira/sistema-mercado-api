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
      if (name == null || name.isBlank()) throw new BusinessException("Nome do produto é obrigatório");
      if (category == null) throw new BusinessException("Categoria é obrigatória");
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

   public void deactivate() {
      this.active = false;
   }

   public void activate() {
      this.active = true;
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
