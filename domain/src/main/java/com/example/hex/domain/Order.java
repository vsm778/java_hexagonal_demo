package com.example.hex.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public final class Order {
  private final OrderId id;
  private final String customerId;
  private final List<OrderItem> items;
  private final Money total;
  private final Instant createdAt;

  private Order(OrderId id, String customerId, List<OrderItem> items, Money total, Instant createdAt) {
    this.id = Objects.requireNonNull(id, "id");
    this.customerId = requireNonBlank(customerId, "customerId");
    this.items = List.copyOf(items);
    if (this.items.isEmpty()) throw new IllegalArgumentException("Order must have at least 1 item");
    this.total = Objects.requireNonNull(total, "total");
    this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
  }

  public static Order createNew(String customerId, List<OrderItem> items, Money total, Instant now) {
    return new Order(OrderId.newId(), customerId, items, total, now);
  }

  public OrderId id() { return id; }
  public String customerId() { return customerId; }
  public List<OrderItem> items() { return items; }
  public Money total() { return total; }
  public Instant createdAt() { return createdAt; }

  private static String requireNonBlank(String v, String name) {
    if (v == null || v.isBlank()) throw new IllegalArgumentException(name + " is blank");
    return v;
  }
}
