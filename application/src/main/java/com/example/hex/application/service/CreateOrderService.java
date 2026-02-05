package com.example.hex.application.service;

import com.example.hex.application.port.in.CreateOrderUseCase;
import com.example.hex.application.port.out.OrderEventPublisherPort;
import com.example.hex.application.port.out.OrderRepositoryPort;
import com.example.hex.application.port.out.PricingPort;
import com.example.hex.domain.Money;
import com.example.hex.domain.Order;
import com.example.hex.domain.OrderItem;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public final class CreateOrderService implements CreateOrderUseCase {

  private final PricingPort pricingPort;
  private final OrderRepositoryPort repositoryPort;
  private final OrderEventPublisherPort eventPublisherPort;
  private final Clock clock;

  public CreateOrderService(PricingPort pricingPort,
                            OrderRepositoryPort repositoryPort,
                            OrderEventPublisherPort eventPublisherPort,
                            Clock clock) {
    this.pricingPort = Objects.requireNonNull(pricingPort);
    this.repositoryPort = Objects.requireNonNull(repositoryPort);
    this.eventPublisherPort = Objects.requireNonNull(eventPublisherPort);
    this.clock = Objects.requireNonNull(clock);
  }

  @Override
  public Result create(Command cmd) {
    Objects.requireNonNull(cmd);

    List<OrderItem> items = cmd.items().stream()
        .map(i -> new OrderItem(i.sku(), i.quantity()))
        .toList();

    Money total = pricingPort.price(cmd.customerId(), items, cmd.currency());

    Instant now = clock.instant();
    Order order = Order.createNew(cmd.customerId(), items, total, now);

    // IMPORTANT: repo + outbox publisher are both part of the same DB transaction,
    // enforced by TransactionalCreateOrderUseCase wrapper (bootstrap module).
    repositoryPort.save(order);
    eventPublisherPort.orderCreated(order);

    return new Result(order.id().value().toString());
  }
}
