package dev.crypto.order.application.port.in;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.order.domain.command.CancelAllOrdersCommand;
import dev.crypto.order.domain.command.CancelOrderCommand;
import dev.crypto.order.domain.command.PlaceOrderIntent;
import dev.crypto.order.domain.query.AllOrdersQuery;
import dev.crypto.order.domain.query.OpenOrdersQuery;
import dev.crypto.order.domain.query.OrderStatusQuery;
import reactor.core.publisher.Mono;

public interface OrderTradingUseCase {
  Mono<JsonNode> testOrder(PlaceOrderIntent intent);
  Mono<JsonNode> placeOrder(PlaceOrderIntent intent);
  Mono<JsonNode> cancelOrder(CancelOrderCommand command);
  Mono<JsonNode> cancelAllOrders(CancelAllOrdersCommand command);
  Mono<JsonNode> orderStatus(OrderStatusQuery query);
  Mono<JsonNode> openOrders(OpenOrdersQuery query);
  Mono<JsonNode> allOrders(AllOrdersQuery query);
}
