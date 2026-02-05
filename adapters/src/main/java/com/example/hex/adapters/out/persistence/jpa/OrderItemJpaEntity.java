package com.example.hex.adapters.out.persistence.jpa;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "order_items")
@IdClass(OrderItemKey.class)
public class OrderItemJpaEntity {

  @Id
  @Column(name = "order_id")
  public UUID orderId;

  @Id
  public String sku;

  @Column(nullable = false)
  public int quantity;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", insertable = false, updatable = false)
  public OrderJpaEntity order;
}
