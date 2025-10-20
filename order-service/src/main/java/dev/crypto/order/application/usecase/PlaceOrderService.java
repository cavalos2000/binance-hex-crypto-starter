package dev.crypto.order.application.usecase;

import dev.crypto.order.application.port.in.PlaceOrderUseCase;
import dev.crypto.order.application.port.out.PlaceOnExchange;
import dev.crypto.order.application.port.out.SaveOrder;
import dev.crypto.order.domain.ClientOrderIdGenerator;
import dev.crypto.order.domain.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PlaceOrderService implements PlaceOrderUseCase {
  private final PlaceOnExchange exchange;
  private final SaveOrder repository;
  private final ClientOrderIdGenerator clientOrderIdGenerator;

  @Override
  public Mono<Order> place(Order input) {
    Order order = ensureClientOrderId(input);
    return exchange.place(order)
        .map(placed -> placed.getClientOrderId() == null || placed.getClientOrderId().isBlank()
            ? placed.toBuilder().clientOrderId(order.getClientOrderId()).build()
            : placed)
        .flatMap(repository::save);
  }

  private Order ensureClientOrderId(Order input) {
    if (input.getClientOrderId() != null && !input.getClientOrderId().isBlank()) {
      return input;
    }
    return input.toBuilder()
        .clientOrderId(clientOrderIdGenerator.nextId())
        .build();
  }
}
