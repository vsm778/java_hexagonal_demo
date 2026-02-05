package com.example.hex.adapters.out.http;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

@HttpExchange
public interface PricingApi {

  @PostExchange("/price")
  PriceResponse price(@RequestBody PriceRequest request);

  record PriceRequest(String customerId, String currency, List<Item> items) {}
  record Item(String sku, int quantity) {}

  // total as String to avoid double surprises
  record PriceResponse(String total, String currency) {}
}
