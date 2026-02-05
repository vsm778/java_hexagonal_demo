package com.example.hex.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {
  public Money {
    Objects.requireNonNull(amount, "amount");
    Objects.requireNonNull(currency, "currency");
    if (amount.scale() > 2) throw new IllegalArgumentException("Money scale > 2");
    if (amount.signum() < 0) throw new IllegalArgumentException("Money must be >= 0");
    if (currency.isBlank()) throw new IllegalArgumentException("Currency is blank");
  }

  public Money add(Money other) {
    if (!currency.equals(other.currency)) throw new IllegalArgumentException("Currency mismatch");
    return new Money(amount.add(other.amount), currency);
  }
}
