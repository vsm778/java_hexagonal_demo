package com.example.hex.application.port.out;

import com.example.hex.domain.Money;
import com.example.hex.domain.OrderItem;

import java.util.List;

public interface PricingPort {
  Money price(String customerId, List<OrderItem> items, String currency);
}
