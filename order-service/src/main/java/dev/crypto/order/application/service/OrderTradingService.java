package dev.crypto.order.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.crypto.order.application.dto.AllOrdersRequest;
import dev.crypto.order.application.dto.CancelAllOrdersRequest;
import dev.crypto.order.application.dto.CancelOrderRequest;
import dev.crypto.order.application.dto.OpenOrdersRequest;
import dev.crypto.order.application.dto.OrderStatusRequest;
import dev.crypto.order.application.dto.PlaceOrderRequest;
import dev.crypto.order.application.port.in.OrderTradingUseCase;
import dev.crypto.order.application.port.out.BinanceOrderPort;
import dev.crypto.order.domain.ClientOrderIdGenerator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderTradingService implements OrderTradingUseCase {

  private final BinanceOrderPort orderPort;
  private final ClientOrderIdGenerator clientOrderIdGenerator;
  private final ObjectMapper objectMapper;

  @Override
  public Mono<JsonNode> testOrder(@Valid PlaceOrderRequest request) {
    String clientOrderId = clientOrderIdGenerator.nextId();
    return orderPort.testOrder(orderParams(request, clientOrderId))
        .map(json -> ensureClientOrderId(json, clientOrderId));
  }

  @Override
  public Mono<JsonNode> placeOrder(@Valid PlaceOrderRequest request) {
    String clientOrderId = clientOrderIdGenerator.nextId();
    return orderPort.placeOrder(orderParams(request, clientOrderId))
        .map(json -> ensureClientOrderId(json, clientOrderId));
  }

  @Override
  public Mono<JsonNode> cancelOrder(@Valid CancelOrderRequest request) {
    request.validateIdentifiers();
    if (request.symbol() == null || request.symbol().isBlank()) {
      return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "symbol is required"));
    }
    Map<String, String> params = baseParams();
    params.put("symbol", request.symbol());
    put(params, "orderId", request.orderId());
    put(params, "origClientOrderId", request.origClientOrderId());
    put(params, "newClientOrderId", request.newClientOrderId());
    put(params, "recvWindow", request.recvWindow());
    return orderPort.cancelOrder(params);
  }

  @Override
  public Mono<JsonNode> cancelAllOrders(@Valid CancelAllOrdersRequest request) {
    Map<String, String> params = baseParams();
    params.put("symbol", request.symbol());
    put(params, "recvWindow", request.recvWindow());
    return orderPort.cancelAllOrders(params);
  }

  @Override
  public Mono<JsonNode> orderStatus(@Valid OrderStatusRequest request) {
    request.validateIdentifiers();
    Map<String, String> params = baseParams();
    params.put("symbol", request.symbol());
    put(params, "orderId", request.orderId());
    put(params, "origClientOrderId", request.origClientOrderId());
    put(params, "recvWindow", request.recvWindow());
    return orderPort.getOrder(params);
  }

  @Override
  public Mono<JsonNode> openOrders(@Valid OpenOrdersRequest request) {
    Map<String, String> params = baseParams();
    put(params, "symbol", request.symbol());
    put(params, "recvWindow", request.recvWindow());
    return orderPort.getOpenOrders(params);
  }

  @Override
  public Mono<JsonNode> allOrders(@Valid AllOrdersRequest request) {
    Map<String, String> params = baseParams();
    params.put("symbol", request.symbol());
    put(params, "orderId", request.orderId());
    put(params, "startTime", request.startTime());
    put(params, "endTime", request.endTime());
    put(params, "limit", request.limit());
    put(params, "recvWindow", request.recvWindow());
    return orderPort.getAllOrders(params);
  }

  private Map<String, String> orderParams(PlaceOrderRequest request, String clientOrderId) {
    Map<String, String> params = baseParams();
    params.put("symbol", request.symbol());
    params.put("side", request.side().name());
    params.put("type", request.type().name());
    put(params, "timeInForce", request.timeInForce());
    put(params, "quantity", request.quantity());
    put(params, "quoteOrderQty", request.quoteOrderQty());
    put(params, "price", request.price());
    params.put("newClientOrderId", clientOrderId);
    put(params, "stopPrice", request.stopPrice());
    put(params, "trailingDelta", request.trailingDelta());
    put(params, "icebergQty", request.icebergQty());
    put(params, "newOrderRespType", request.newOrderRespType());
    put(params, "recvWindow", request.recvWindow());
    return params;
  }

  private Map<String, String> baseParams() {
    return new LinkedHashMap<>();
  }

  private void put(Map<String, String> params, String key, Object value) {
    if (value == null) {
      return;
    }
    if (value instanceof String str) {
      if (str.isBlank()) {
        return;
      }
      params.put(key, str);
    } else {
      params.put(key, value.toString());
    }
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
