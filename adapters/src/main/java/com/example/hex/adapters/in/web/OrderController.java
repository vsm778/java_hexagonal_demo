package com.example.hex.adapters.in.web;

import com.example.hex.application.port.in.CreateOrderUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

  private final CreateOrderUseCase createOrder;

  public OrderController(CreateOrderUseCase createOrder) {
    this.createOrder = createOrder;
  }

  @PostMapping
  public ResponseEntity<CreateOrderResponse> create(@RequestBody CreateOrderRequest req) {
    var cmd = new CreateOrderUseCase.Command(
        req.customerId(),
        req.items().stream().map(i -> new CreateOrderUseCase.Command.Item(i.sku(), i.quantity())).toList(),
        req.currency()
    );

    var result = createOrder.create(cmd);
    return ResponseEntity.ok(new CreateOrderResponse(result.orderId()));
  }

  public record CreateOrderRequest(String customerId, List<Item> items, String currency) {
    public record Item(String sku, int quantity) {}
  }

  public record CreateOrderResponse(String orderId) {}
}
