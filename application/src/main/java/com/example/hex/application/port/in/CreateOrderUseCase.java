package com.example.hex.application.port.in;

import java.util.List;

public interface CreateOrderUseCase {
  Result create(Command cmd);

  record Command(String customerId, List<Item> items, String currency) {
    public record Item(String sku, int quantity) {}
  }

  record Result(String orderId) {}
}
