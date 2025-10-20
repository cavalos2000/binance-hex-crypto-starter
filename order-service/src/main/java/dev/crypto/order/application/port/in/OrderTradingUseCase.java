package dev.crypto.order.application.port.in;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.order.application.dto.AllOrdersRequest;
import dev.crypto.order.application.dto.CancelAllOrdersRequest;
import dev.crypto.order.application.dto.CancelOrderRequest;
import dev.crypto.order.application.dto.OpenOrdersRequest;
import dev.crypto.order.application.dto.OrderStatusRequest;
import dev.crypto.order.application.dto.PlaceOrderRequest;
import reactor.core.publisher.Mono;

public interface OrderTradingUseCase {
  Mono<JsonNode> testOrder(PlaceOrderRequest request);
  Mono<JsonNode> placeOrder(PlaceOrderRequest request);
  Mono<JsonNode> cancelOrder(CancelOrderRequest request);
  Mono<JsonNode> cancelAllOrders(CancelAllOrdersRequest request);
  Mono<JsonNode> orderStatus(OrderStatusRequest request);
  Mono<JsonNode> openOrders(OpenOrdersRequest request);
  Mono<JsonNode> allOrders(AllOrdersRequest request);
}
