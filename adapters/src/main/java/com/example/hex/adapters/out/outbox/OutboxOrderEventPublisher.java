package com.example.hex.adapters.out.outbox;

import com.example.hex.application.port.out.OrderEventPublisherPort;
import com.example.hex.adapters.out.outbox.jpa.OutboxJpaEntity;
import com.example.hex.domain.Order;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.util.UUID;

public class OutboxOrderEventPublisher implements OrderEventPublisherPort {

  private final OutboxRepository repo;
  private final ObjectMapper om;
  private final Clock clock;

  public OutboxOrderEventPublisher(OutboxRepository repo, ObjectMapper om, Clock clock) {
    this.repo = repo;
    this.om = om;
    this.clock = clock;
  }

  @Override
  public void orderCreated(Order order) {
    try {
      var payload = om.writeValueAsString(new OrderCreatedPayload(
          order.id().value().toString(),
          order.customerId(),
          order.total().amount().toPlainString(),
          order.total().currency(),
          order.createdAt().toString()
      ));

      OutboxJpaEntity e = new OutboxJpaEntity();
      e.id = UUID.randomUUID();
      e.aggregateType = "Order";
      e.aggregateId = order.id().value();
      e.eventType = "order.created";
      e.payload = payload;
      e.createdAt = clock.instant();
      e.publishedAt = null;
      e.publishAttempts = 0;
      e.lastError = null;

      repo.save(e);
    } catch (Exception ex) {
      throw new IllegalStateException("Failed to serialize outbox payload", ex);
    }
  }

  public record OrderCreatedPayload(String orderId, String customerId, String total, String currency, String createdAt) {}
}
