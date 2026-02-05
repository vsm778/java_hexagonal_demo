package com.example.hex.bootstrap;

import com.example.hex.application.port.in.CreateOrderUseCase;
import org.springframework.transaction.annotation.Transactional;

public class TransactionalCreateOrderUseCase implements CreateOrderUseCase {

  private final CreateOrderUseCase delegate;

  public TransactionalCreateOrderUseCase(CreateOrderUseCase delegate) {
    this.delegate = delegate;
  }

  @Override
  @Transactional
  public Result create(Command cmd) {
    return delegate.create(cmd);
  }
}
