package dev.crypto.order.infra.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.order.application.dto.AllOrdersRequest;
import dev.crypto.order.application.dto.CancelAllOrdersRequest;
import dev.crypto.order.application.dto.CancelOrderRequest;
import dev.crypto.order.application.dto.OpenOrdersRequest;
import dev.crypto.order.application.dto.OrderStatusRequest;
import dev.crypto.order.application.dto.PlaceOrderRequest;
import dev.crypto.order.application.port.in.OrderTradingUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/orders", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Validated
public class OrderController {

  private final OrderTradingUseCase tradingUseCase;

  @PostMapping(path = "/test", consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> testOrder(@RequestBody @Valid PlaceOrderRequest request) {
    return tradingUseCase.testOrder(request);
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> placeOrder(@RequestBody @Valid PlaceOrderRequest request) {
    return tradingUseCase.placeOrder(request);
  }

  @DeleteMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> cancelOrder(@RequestBody @Valid CancelOrderRequest request) {
    return tradingUseCase.cancelOrder(request);
  }

  @DeleteMapping(path = "/all", consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> cancelAll(@RequestBody @Valid CancelAllOrdersRequest request) {
    return tradingUseCase.cancelAllOrders(request);
  }

  @GetMapping
  public Mono<JsonNode> getOrder(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "orderId", required = false) Long orderId,
      @RequestParam(name = "origClientOrderId", required = false) String origClientOrderId,
      @RequestParam(name = "recvWindow", required = false) Long recvWindow) {
    OrderStatusRequest request = new OrderStatusRequest(symbol, orderId, origClientOrderId, recvWindow);
    request.validateIdentifiers();
    return tradingUseCase.orderStatus(request);
  }

  @GetMapping("/open")
  public Mono<JsonNode> openOrders(
      @RequestParam(name = "symbol", required = false) String symbol,
      @RequestParam(name = "recvWindow", required = false) Long recvWindow) {
    return tradingUseCase.openOrders(new OpenOrdersRequest(symbol, recvWindow));
  }

  @GetMapping("/all")
  public Mono<JsonNode> allOrders(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "orderId", required = false) Long orderId,
      @RequestParam(name = "startTime", required = false) Long startTime,
      @RequestParam(name = "endTime", required = false) Long endTime,
      @RequestParam(name = "limit", required = false) Integer limit,
      @RequestParam(name = "recvWindow", required = false) Long recvWindow) {
    AllOrdersRequest request = new AllOrdersRequest(symbol, orderId, startTime, endTime, limit, recvWindow);
    return tradingUseCase.allOrders(request);
  }
}
