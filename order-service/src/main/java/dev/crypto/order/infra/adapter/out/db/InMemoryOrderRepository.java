package dev.crypto.order.infra.adapter.out.db;

import dev.crypto.order.application.port.out.SaveOrder;
import dev.crypto.order.domain.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryOrderRepository implements SaveOrder {
  private final Map<String, Order> db = new ConcurrentHashMap<>();
  @Override public Mono<Order> save(Order o) {
    db.put(o.getClientOrderId(), o);
    return Mono.just(o);
  }
}