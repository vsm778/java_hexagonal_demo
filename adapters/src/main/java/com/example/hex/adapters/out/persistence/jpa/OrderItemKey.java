package com.example.hex.adapters.out.persistence.jpa;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class OrderItemKey implements Serializable {
  public UUID orderId;
  public String sku;

  public OrderItemKey() {}
  public OrderItemKey(UUID orderId, String sku) { this.orderId = orderId; this.sku = sku; }

  @Override public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof OrderItemKey k)) return false;
    return Objects.equals(orderId, k.orderId) && Objects.equals(sku, k.sku);
  }
  @Override public int hashCode() { return Objects.hash(orderId, sku); }
}
