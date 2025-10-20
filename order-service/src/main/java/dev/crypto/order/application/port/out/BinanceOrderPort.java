package dev.crypto.order.application.port.out;

import com.fasterxml.jackson.databind.JsonNode;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface BinanceOrderPort {
  Mono<JsonNode> testOrder(Map<String, String> params);
  Mono<JsonNode> placeOrder(Map<String, String> params);
  Mono<JsonNode> cancelOrder(Map<String, String> params);
  Mono<JsonNode> cancelAllOrders(Map<String, String> params);
  Mono<JsonNode> getOrder(Map<String, String> params);
  Mono<JsonNode> getOpenOrders(Map<String, String> params);
  Mono<JsonNode> getAllOrders(Map<String, String> params);
}
