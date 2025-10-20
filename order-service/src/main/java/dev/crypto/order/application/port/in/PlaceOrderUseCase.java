package dev.crypto.order.application.port.in;

import dev.crypto.order.domain.Order;
import reactor.core.publisher.Mono;

public interface PlaceOrderUseCase {
  Mono<Order> place(Order input);
}