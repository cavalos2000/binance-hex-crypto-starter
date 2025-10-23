package dev.crypto.order.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.crypto.order.application.mapper.OrderCommandMapper;
import dev.crypto.order.application.port.in.OrderTradingUseCase;
import dev.crypto.order.application.port.out.BinanceOrderPort;
import dev.crypto.order.domain.ClientOrderIdGenerator;
import dev.crypto.order.domain.command.CancelAllOrdersCommand;
import dev.crypto.order.domain.command.CancelOrderCommand;
import dev.crypto.order.domain.command.PlaceOrderCommand;
import dev.crypto.order.domain.command.PlaceOrderIntent;
import dev.crypto.order.domain.query.AllOrdersQuery;
import dev.crypto.order.domain.query.OpenOrdersQuery;
import dev.crypto.order.domain.query.OrderStatusQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class OrderTradingService implements OrderTradingUseCase {

  private final BinanceOrderPort orderPort;
  private final ClientOrderIdGenerator clientOrderIdGenerator;
  private final ObjectMapper objectMapper;
  private final OrderCommandMapper commandMapper;

  @Override
  public Mono<JsonNode> testOrder(PlaceOrderIntent intent) {
    String clientOrderId = clientOrderIdGenerator.nextId();
    PlaceOrderCommand command = commandMapper.toPlaceOrderCommand(intent, clientOrderId);
    return orderPort.testOrder(command)
        .map(json -> ensureClientOrderId(json, command.clientOrderId()));
  }

  @Override
  public Mono<JsonNode> placeOrder(PlaceOrderIntent intent) {
    String clientOrderId = clientOrderIdGenerator.nextId();
    PlaceOrderCommand command = commandMapper.toPlaceOrderCommand(intent, clientOrderId);
    return orderPort.placeOrder(command)
        .map(json -> ensureClientOrderId(json, command.clientOrderId()));
  }

  @Override
  public Mono<JsonNode> cancelOrder(CancelOrderCommand command) {
    return orderPort.cancelOrder(command);
  }

  @Override
  public Mono<JsonNode> cancelAllOrders(CancelAllOrdersCommand command) {
    return orderPort.cancelAllOrders(command);
  }

  @Override
  public Mono<JsonNode> orderStatus(OrderStatusQuery query) {
    return orderPort.getOrder(query);
  }

  @Override
  public Mono<JsonNode> openOrders(OpenOrdersQuery query) {
    return orderPort.getOpenOrders(query);
  }

  @Override
  public Mono<JsonNode> allOrders(AllOrdersQuery query) {
    return orderPort.getAllOrders(query);
  }

  private JsonNode ensureClientOrderId(JsonNode json, String clientOrderId) {
    if (json == null || json.isNull()) {
      ObjectNode node = objectMapper.createObjectNode();
      node.put("clientOrderId", clientOrderId);
      return node;
    }
    if (json.isObject()) {
      ObjectNode node = (ObjectNode) json;
      if (!node.hasNonNull("clientOrderId") || node.get("clientOrderId").asText().isBlank()) {
        node.put("clientOrderId", clientOrderId);
      }
      return node;
    }
    return json;
  }
}
