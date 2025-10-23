package dev.crypto.order.infra.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import dev.crypto.order.application.dto.AllOrdersRequest;
import dev.crypto.order.application.dto.CancelAllOrdersRequest;
import dev.crypto.order.application.dto.CancelOrderRequest;
import dev.crypto.order.application.dto.OpenOrdersRequest;
import dev.crypto.order.application.dto.OrderStatusRequest;
import dev.crypto.order.application.dto.PlaceOrderRequest;
import dev.crypto.order.application.mapper.OrderCommandMapper;
import dev.crypto.order.application.port.in.OrderTradingUseCase;
import dev.crypto.order.domain.command.CancelAllOrdersCommand;
import dev.crypto.order.domain.command.CancelOrderCommand;
import dev.crypto.order.domain.command.PlaceOrderIntent;
import dev.crypto.order.domain.query.AllOrdersQuery;
import dev.crypto.order.domain.query.OpenOrdersQuery;
import dev.crypto.order.domain.query.OrderStatusQuery;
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
  private final OrderCommandMapper commandMapper;

  @PostMapping(path = "/test", consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> testOrder(@RequestBody @Valid PlaceOrderRequest request) {
    PlaceOrderIntent intent = commandMapper.toPlaceOrderIntent(request);
    return tradingUseCase.testOrder(intent);
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> placeOrder(@RequestBody @Valid PlaceOrderRequest request) {
    PlaceOrderIntent intent = commandMapper.toPlaceOrderIntent(request);
    return tradingUseCase.placeOrder(intent);
  }

  @DeleteMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> cancelOrder(@RequestBody @Valid CancelOrderRequest request) {
    request.validateIdentifiers();
    CancelOrderCommand command = commandMapper.toCancelOrderCommand(request);
    return tradingUseCase.cancelOrder(command);
  }

  @DeleteMapping(path = "/all", consumes = MediaType.APPLICATION_JSON_VALUE)
  public Mono<JsonNode> cancelAll(@RequestBody @Valid CancelAllOrdersRequest request) {
    CancelAllOrdersCommand command = commandMapper.toCancelAllOrdersCommand(request);
    return tradingUseCase.cancelAllOrders(command);
  }

  @GetMapping
  public Mono<JsonNode> getOrder(
      @RequestParam(name = "symbol") String symbol,
      @RequestParam(name = "orderId", required = false) Long orderId,
      @RequestParam(name = "origClientOrderId", required = false) String origClientOrderId,
      @RequestParam(name = "recvWindow", required = false) Long recvWindow) {
    OrderStatusRequest request = new OrderStatusRequest(symbol, orderId, origClientOrderId, recvWindow);
    request.validateIdentifiers();
    OrderStatusQuery query = commandMapper.toOrderStatusQuery(request);
    return tradingUseCase.orderStatus(query);
  }

  @GetMapping("/open")
  public Mono<JsonNode> openOrders(
      @RequestParam(name = "symbol", required = false) String symbol,
      @RequestParam(name = "recvWindow", required = false) Long recvWindow) {
    OpenOrdersRequest request = new OpenOrdersRequest(symbol, recvWindow);
    OpenOrdersQuery query = commandMapper.toOpenOrdersQuery(request);
    return tradingUseCase.openOrders(query);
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
    AllOrdersQuery query = commandMapper.toAllOrdersQuery(request);
    return tradingUseCase.allOrders(query);
  }
}
