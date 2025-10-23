package dev.crypto.order.application.mapper;

import dev.crypto.order.application.dto.AllOrdersRequest;
import dev.crypto.order.application.dto.CancelAllOrdersRequest;
import dev.crypto.order.application.dto.CancelOrderRequest;
import dev.crypto.order.application.dto.OpenOrdersRequest;
import dev.crypto.order.application.dto.OrderStatusRequest;
import dev.crypto.order.application.dto.PlaceOrderRequest;
import dev.crypto.order.domain.NewOrderResponseType;
import dev.crypto.order.domain.OrderSide;
import dev.crypto.order.domain.OrderSize;
import dev.crypto.order.domain.OrderType;
import dev.crypto.order.domain.Price;
import dev.crypto.order.domain.Symbol;
import dev.crypto.order.domain.TimeInForce;
import dev.crypto.order.domain.query.AllOrdersQuery;
import dev.crypto.order.domain.command.CancelAllOrdersCommand;
import dev.crypto.order.domain.command.CancelOrderCommand;
import dev.crypto.order.domain.query.OpenOrdersQuery;
import dev.crypto.order.domain.query.OrderStatusQuery;
import dev.crypto.order.domain.command.PlaceOrderCommand;
import dev.crypto.order.domain.command.PlaceOrderIntent;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Component
public class OrderCommandMapper {

  public PlaceOrderIntent toPlaceOrderIntent(PlaceOrderRequest request) {
    Symbol symbol = Symbol.of(request.symbol());
    OrderSide side = request.side();
    OrderType type = request.type();

    OrderSize size = resolvePrimarySize(request.quantity(), request.quoteOrderQty());
    Optional<TimeInForce> timeInForce = resolveTimeInForce(type, request.timeInForce());
    Optional<Price> limitPrice = optionalBigDecimal(request.price()).map(Price::of);
    Optional<Price> stopPrice = optionalBigDecimal(request.stopPrice()).map(Price::of);
    Optional<Integer> trailingDelta = optionalInteger(request.trailingDelta());
    Optional<OrderSize> icebergSize = optionalBigDecimal(request.icebergQty())
        .map(OrderSize::base);
    Optional<NewOrderResponseType> responseType = Optional.ofNullable(request.newOrderRespType());
    Optional<Duration> recvWindow = optionalLong(request.recvWindow()).map(Duration::ofMillis);

    return new PlaceOrderIntent(
        symbol,
        side,
        type,
        timeInForce,
        size,
        limitPrice,
        stopPrice,
        trailingDelta,
        icebergSize,
        responseType,
        recvWindow
    );
  }

  public PlaceOrderCommand toPlaceOrderCommand(PlaceOrderIntent intent, String clientOrderId) {
    return new PlaceOrderCommand(
        intent.symbol(),
        intent.side(),
        intent.type(),
        intent.timeInForce(),
        intent.size(),
        intent.limitPrice(),
        intent.stopPrice(),
        intent.trailingDelta(),
        intent.icebergSize(),
        intent.responseType(),
        intent.recvWindow(),
        clientOrderId
    );
  }

  public CancelOrderCommand toCancelOrderCommand(CancelOrderRequest request) {
    Symbol symbol = Symbol.of(request.symbol());
    Optional<Long> orderId = Optional.ofNullable(request.orderId());
    Optional<String> origClientOrderId = optionalString(request.origClientOrderId());
    Optional<String> newClientOrderId = optionalString(request.newClientOrderId());
    Optional<Duration> recvWindow = optionalLong(request.recvWindow()).map(Duration::ofMillis);
    return new CancelOrderCommand(symbol, orderId, origClientOrderId, newClientOrderId, recvWindow);
  }

  public CancelAllOrdersCommand toCancelAllOrdersCommand(CancelAllOrdersRequest request) {
    Symbol symbol = Symbol.of(request.symbol());
    Optional<Duration> recvWindow = optionalLong(request.recvWindow()).map(Duration::ofMillis);
    return new CancelAllOrdersCommand(symbol, recvWindow);
  }

  public OrderStatusQuery toOrderStatusQuery(OrderStatusRequest request) {
    Symbol symbol = Symbol.of(request.symbol());
    Optional<Long> orderId = Optional.ofNullable(request.orderId());
    Optional<String> origClientOrderId = optionalString(request.origClientOrderId());
    Optional<Duration> recvWindow = optionalLong(request.recvWindow()).map(Duration::ofMillis);
    return new OrderStatusQuery(symbol, orderId, origClientOrderId, recvWindow);
  }

  public OpenOrdersQuery toOpenOrdersQuery(OpenOrdersRequest request) {
    Optional<Symbol> symbol = optionalString(request.symbol()).map(Symbol::of);
    Optional<Duration> recvWindow = optionalLong(request.recvWindow()).map(Duration::ofMillis);
    return new OpenOrdersQuery(symbol, recvWindow);
  }

  public AllOrdersQuery toAllOrdersQuery(AllOrdersRequest request) {
    Symbol symbol = Symbol.of(request.symbol());
    Optional<Long> orderId = Optional.ofNullable(request.orderId());
    Optional<Instant> startTime = optionalLong(request.startTime()).map(Instant::ofEpochMilli);
    Optional<Instant> endTime = optionalLong(request.endTime()).map(Instant::ofEpochMilli);
    Optional<Integer> limit = Optional.ofNullable(request.limit());
    Optional<Duration> recvWindow = optionalLong(request.recvWindow()).map(Duration::ofMillis);
    return new AllOrdersQuery(symbol, orderId, startTime, endTime, limit, recvWindow);
  }

  private OrderSize resolvePrimarySize(String quantity, String quoteOrderQty) {
    if (StringUtils.hasText(quantity)) {
      return OrderSize.base(parseBigDecimal(quantity, "quantity"));
    }
    if (StringUtils.hasText(quoteOrderQty)) {
      return OrderSize.quote(parseBigDecimal(quoteOrderQty, "quoteOrderQty"));
    }
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity or quoteOrderQty must be provided");
  }

  private Optional<BigDecimal> optionalBigDecimal(String value) {
    if (!StringUtils.hasText(value)) {
      return Optional.empty();
    }
    return Optional.of(parseBigDecimal(value, "numeric field"));
  }

  private BigDecimal parseBigDecimal(String value, String fieldName) {
    try {
      return new BigDecimal(value.trim());
    } catch (NumberFormatException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid decimal value for " + fieldName);
    }
  }

  private Optional<Integer> optionalInteger(String value) {
    if (!StringUtils.hasText(value)) {
      return Optional.empty();
    }
    try {
      return Optional.of(Integer.parseInt(value.trim()));
    } catch (NumberFormatException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid integer value for trailingDelta");
    }
  }

  private Optional<Long> optionalLong(Long value) {
    return Optional.ofNullable(value).filter(v -> v > 0);
  }

  private Optional<String> optionalString(String value) {
    if (!StringUtils.hasText(value)) {
      return Optional.empty();
    }
    return Optional.of(value.trim());
  }

  private Optional<TimeInForce> resolveTimeInForce(OrderType type, TimeInForce provided) {
    if (provided != null) {
      return Optional.of(provided);
    }
    if (type == OrderType.LIMIT) {
      return Optional.of(TimeInForce.GTC);
    }
    return Optional.empty();
  }
}
