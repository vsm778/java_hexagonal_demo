package com.example.hex.adapters.out.persistence;

import com.example.hex.application.port.out.OrderRepositoryPort;
import com.example.hex.adapters.out.persistence.jpa.OrderItemJpaEntity;
import com.example.hex.adapters.out.persistence.jpa.OrderJpaEntity;
import com.example.hex.domain.Order;
import com.example.hex.domain.OrderItem;

public class PostgresOrderRepositoryAdapter implements OrderRepositoryPort {

  private final OrderSpringDataRepository repo;

  public PostgresOrderRepositoryAdapter(OrderSpringDataRepository repo) {
    this.repo = repo;
  }

  @Override
  public void save(Order order) {
    OrderJpaEntity e = new OrderJpaEntity();
    e.id = order.id().value();
    e.customerId = order.customerId();
    e.currency = order.total().currency();
    e.totalAmount = order.total().amount();
    e.createdAt = order.createdAt();

    for (OrderItem item : order.items()) {
      OrderItemJpaEntity ie = new OrderItemJpaEntity();
      ie.orderId = e.id;
      ie.sku = item.sku();
      ie.quantity = item.quantity();
      ie.order = e;
      e.items.add(ie);
    }

    repo.save(e);
  }
}
