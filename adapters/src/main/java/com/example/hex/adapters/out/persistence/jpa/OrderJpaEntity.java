package com.example.hex.adapters.out.persistence.jpa;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderJpaEntity {

  @Id
  public UUID id;

  @Column(name = "customer_id", nullable = false)
  public String customerId;

  @Column(nullable = false)
  public String currency;

  @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
  public BigDecimal totalAmount;

  @Column(name = "created_at", nullable = false)
  public Instant createdAt;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  public Set<OrderItemJpaEntity> items = new HashSet<>();
}
