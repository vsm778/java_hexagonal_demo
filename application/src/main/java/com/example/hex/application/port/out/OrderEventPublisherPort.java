package com.example.hex.application.port.out;

import com.example.hex.domain.Order;

public interface OrderEventPublisherPort {
  void orderCreated(Order order);
}
