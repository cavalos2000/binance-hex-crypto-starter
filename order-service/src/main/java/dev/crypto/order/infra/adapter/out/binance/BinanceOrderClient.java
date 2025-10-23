package dev.crypto.order.infra.adapter.out.binance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.crypto.order.application.port.out.BinanceOrderPort;
import dev.crypto.order.domain.OrderSize;
import dev.crypto.order.domain.OrderSizeType;
import dev.crypto.order.domain.Symbol;
import dev.crypto.order.domain.query.AllOrdersQuery;
import dev.crypto.order.domain.command.CancelAllOrdersCommand;
import dev.crypto.order.domain.command.CancelOrderCommand;
import dev.crypto.order.domain.query.OpenOrdersQuery;
import dev.crypto.order.domain.query.OrderStatusQuery;
import dev.crypto.order.domain.command.PlaceOrderCommand;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpMethod;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;

@Component
public class BinanceOrderClient implements BinanceOrderPort {

  private final WebClient signedWebClient;
  private final ObjectMapper objectMapper;

  @Autowired
  public BinanceOrderClient(@Qualifier("binanceSignedWebClient") WebClient signedWebClient,
                            ObjectMapper objectMapper) {
    this.signedWebClient = signedWebClient;
    this.objectMapper = objectMapper;
  }

  @Override
  public Mono<JsonNode> testOrder(PlaceOrderCommand command) {
    return exchange(HttpMethod.POST, "/api/v3/order/test", placeOrderParams(command));
  }

  @Override
  public Mono<JsonNode> placeOrder(PlaceOrderCommand command) {
    return exchange(HttpMethod.POST, "/api/v3/order", placeOrderParams(command));
  }

  @Override
  public Mono<JsonNode> cancelOrder(CancelOrderCommand command) {
    return exchange(HttpMethod.DELETE, "/api/v3/order", cancelOrderParams(command));
  }

  @Override
  public Mono<JsonNode> cancelAllOrders(CancelAllOrdersCommand command) {
    return exchange(HttpMethod.DELETE, "/api/v3/openOrders", cancelAllParams(command));
  }

  @Override
  public Mono<JsonNode> getOrder(OrderStatusQuery query) {
    return exchange(HttpMethod.GET, "/api/v3/order", orderStatusParams(query));
  }

  @Override
  public Mono<JsonNode> getOpenOrders(OpenOrdersQuery query) {
    return exchange(HttpMethod.GET, "/api/v3/openOrders", openOrdersParams(query));
  }

  @Override
  public Mono<JsonNode> getAllOrders(AllOrdersQuery query) {
    return exchange(HttpMethod.GET, "/api/v3/allOrders", allOrdersParams(query));
  }

  private Map<String, String> placeOrderParams(PlaceOrderCommand command) {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("symbol", command.symbol().value());
    params.put("side", command.side().name());
    params.put("type", command.type().name());
    command.timeInForce().ifPresent(tif -> params.put("timeInForce", tif.name()));

    OrderSize size = command.size();
    if (size.type() == OrderSizeType.BASE) {
      params.put("quantity", size.toExchangeString());
    } else {
      params.put("quoteOrderQty", size.toExchangeString());
    }

    command.limitPrice().ifPresent(price -> params.put("price", price.toExchangeString()));
    params.put("newClientOrderId", command.clientOrderId());
    command.stopPrice().ifPresent(price -> params.put("stopPrice", price.toExchangeString()));
    command.trailingDelta().ifPresent(delta -> params.put("trailingDelta", delta.toString()));
    command.icebergSize().ifPresent(iceberg -> {
      if (iceberg.type() != OrderSizeType.BASE) {
        throw new IllegalArgumentException("icebergQty must use base asset quantity");
      }
      params.put("icebergQty", iceberg.toExchangeString());
    });
    command.responseType().ifPresent(resp -> params.put("newOrderRespType", resp.name()));
    command.recvWindow().ifPresent(window -> params.put("recvWindow", Long.toString(window.toMillis())));
    return params;
  }

  private Map<String, String> cancelOrderParams(CancelOrderCommand command) {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("symbol", command.symbol().value());
    command.orderId().ifPresent(id -> params.put("orderId", id.toString()));
    command.originalClientOrderId().ifPresent(id -> params.put("origClientOrderId", id));
    command.newClientOrderId().ifPresent(id -> params.put("newClientOrderId", id));
    command.recvWindow().ifPresent(window -> params.put("recvWindow", Long.toString(window.toMillis())));
    return params;
  }

  private Map<String, String> cancelAllParams(CancelAllOrdersCommand command) {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("symbol", command.symbol().value());
    command.recvWindow().ifPresent(window -> params.put("recvWindow", Long.toString(window.toMillis())));
    return params;
  }

  private Map<String, String> orderStatusParams(OrderStatusQuery query) {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("symbol", query.symbol().value());
    query.orderId().ifPresent(id -> params.put("orderId", id.toString()));
    query.originalClientOrderId().ifPresent(id -> params.put("origClientOrderId", id));
    query.recvWindow().ifPresent(window -> params.put("recvWindow", Long.toString(window.toMillis())));
    return params;
  }

  private Map<String, String> openOrdersParams(OpenOrdersQuery query) {
    Map<String, String> params = new LinkedHashMap<>();
    query.symbol().map(Symbol::value).ifPresent(symbol -> params.put("symbol", symbol));
    query.recvWindow().ifPresent(window -> params.put("recvWindow", Long.toString(window.toMillis())));
    return params;
  }

  private Map<String, String> allOrdersParams(AllOrdersQuery query) {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("symbol", query.symbol().value());
    query.orderId().ifPresent(id -> params.put("orderId", id.toString()));
    query.startTime().ifPresent(instant -> params.put("startTime", toMillisString(instant)));
    query.endTime().ifPresent(instant -> params.put("endTime", toMillisString(instant)));
    query.limit().ifPresent(limit -> params.put("limit", limit.toString()));
    query.recvWindow().ifPresent(window -> params.put("recvWindow", Long.toString(window.toMillis())));
    return params;
  }

  private String toMillisString(Instant instant) {
    return Long.toString(instant.toEpochMilli());
  }

  private Mono<JsonNode> exchange(HttpMethod method, String path, Map<String, String> params) {
    WebClient.RequestHeadersUriSpec<?> request;
    if (GET.equals(method)) {
      request = signedWebClient.get();
    } else if (POST.equals(method)) {
      request = signedWebClient.post();
    } else if (DELETE.equals(method)) {
      request = signedWebClient.delete();
    } else {
      throw new IllegalArgumentException("Unsupported method: " + method);
    }

    return request.uri(uriBuilder -> {
          uriBuilder.path(path);
          params.forEach((key, value) -> uriBuilder.queryParam(key, value));
          return uriBuilder.build();
        })
        .retrieve()
        .bodyToMono(JsonNode.class)
        .switchIfEmpty(Mono.fromCallable(objectMapper::createObjectNode));
  }
}
