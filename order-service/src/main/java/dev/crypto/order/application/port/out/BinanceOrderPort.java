package dev.crypto.order.application.port.out;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.order.domain.query.AllOrdersQuery;
import dev.crypto.order.domain.command.CancelAllOrdersCommand;
import dev.crypto.order.domain.command.CancelOrderCommand;
import dev.crypto.order.domain.query.OpenOrdersQuery;
import dev.crypto.order.domain.query.OrderStatusQuery;
import dev.crypto.order.domain.command.PlaceOrderCommand;
import reactor.core.publisher.Mono;

public interface BinanceOrderPort {
  Mono<JsonNode> testOrder(PlaceOrderCommand command);
  Mono<JsonNode> placeOrder(PlaceOrderCommand command);
  Mono<JsonNode> cancelOrder(CancelOrderCommand command);
  Mono<JsonNode> cancelAllOrders(CancelAllOrdersCommand command);
  Mono<JsonNode> getOrder(OrderStatusQuery query);
  Mono<JsonNode> getOpenOrders(OpenOrdersQuery query);
  Mono<JsonNode> getAllOrders(AllOrdersQuery query);
}
