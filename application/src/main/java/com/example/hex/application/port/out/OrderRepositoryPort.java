package com.example.hex.application.port.out;

import com.example.hex.domain.Order;

public interface OrderRepositoryPort {
  void save(Order order);
}
