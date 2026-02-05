package com.example.hex.adapters.in.rabbit;

import com.example.hex.application.port.in.CreateOrderUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

import java.util.List;

public class OrderCommandListener {

  private final CreateOrderUseCase useCase;
  private final ObjectMapper om;

  public OrderCommandListener(CreateOrderUseCase useCase, ObjectMapper om) {
    this.useCase = useCase;
    this.om = om;
  }

  @RabbitListener(queues = "${app.rabbit.command-queue}")
  public void onMessage(String json) throws Exception {
    CreateOrderCommandMessage msg = om.readValue(json, CreateOrderCommandMessage.class);

    var cmd = new CreateOrderUseCase.Command(
        msg.customerId(),
        msg.items().stream()
            .map(i -> new CreateOrderUseCase.Command.Item(i.sku(), i.quantity()))
            .toList(),
        msg.currency()
    );
    useCase.create(cmd);
  }

  public record CreateOrderCommandMessage(String customerId, List<Item> items, String currency) {
    public record Item(String sku, int quantity) {}
  }
}
