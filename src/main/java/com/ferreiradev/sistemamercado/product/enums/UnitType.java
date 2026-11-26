package com.ferreiradev.sistemamercado.product.enums;

public enum UnitType {
   // item individual (ex.: 1 camisa).
   UN("Unidade", "Item individual"),

   // Unidade de peso (ex.: 2,5 kg de arroz).
   KG("Quilograma", "Unidade de massa"),

   // Unidade de volume (ex.: 1 L de leite)
   L("Litro", "Unidade de volume"),

   // agrupamento de itens (ex.: caixa com 12 unidades)
   CX("Caixa", "Agrupamento de itens"),

   // agrupamento de itens (ex.: pacote com 6 unidades)
   PCT("Pacote", "Agrupamento de itens");

   private final String label;
   private final String description;

   UnitType(String label, String description) {
      this.label = label;
      this.description = description;
   }

   public String getLabel() {
      return label;
   }

   public String getDescription() {
      return description;
   }
}
