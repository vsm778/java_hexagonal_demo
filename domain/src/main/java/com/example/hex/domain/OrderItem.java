package com.example.hex.domain;

import java.util.Objects;

public record OrderItem(String sku, int quantity) {
  public OrderItem {
    Objects.requireNonNull(sku, "sku");
    if (sku.isBlank()) throw new IllegalArgumentException("SKU is blank");
    if (quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");
  }
}
