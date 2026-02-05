package com.example.hex.adapters.out.http;

import com.example.hex.application.port.out.PricingPort;
import com.example.hex.domain.Money;
import com.example.hex.domain.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public class PricingHttpClient implements PricingPort {

  private final PricingApi api;

  public PricingHttpClient(PricingApi api) {
    this.api = api;
  }

  @Override
  public Money price(String customerId, List<OrderItem> items, String currency) {
    var req = new PricingApi.PriceRequest(
        customerId,
        currency,
        items.stream()
            .map(i -> new PricingApi.Item(i.sku(), i.quantity()))
            .toList()
    );

    PricingApi.PriceResponse resp = api.price(req);
    return new Money(new BigDecimal(resp.total()), resp.currency());
  }
}
