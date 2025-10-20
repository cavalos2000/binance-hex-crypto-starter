package dev.crypto.order.application.port.out;

import dev.crypto.order.domain.Order;
import reactor.core.publisher.Mono;

public interface SaveOrder {
  Mono<Order> save(Order o);
}