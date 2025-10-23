package dev.crypto.order.domain.command;

import dev.crypto.order.domain.NewOrderResponseType;
import dev.crypto.order.domain.OrderSide;
import dev.crypto.order.domain.OrderSize;
import dev.crypto.order.domain.OrderSizeType;
import dev.crypto.order.domain.OrderType;
import dev.crypto.order.domain.Price;
import dev.crypto.order.domain.Symbol;
import dev.crypto.order.domain.SymbolRulesRegistry;
import dev.crypto.order.domain.TimeInForce;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * Represents a validated intention to place an order before assigning a clientOrderId.
 */
public record PlaceOrderIntent(
    Symbol symbol,
    OrderSide side,
    OrderType type,
    Optional<TimeInForce> timeInForce,
    OrderSize size,
    Optional<Price> limitPrice,
    Optional<Price> stopPrice,
    Optional<Integer> trailingDelta,
    Optional<OrderSize> icebergSize,
    Optional<NewOrderResponseType> responseType,
    Optional<Duration> recvWindow
) {

  public PlaceOrderIntent {
    Objects.requireNonNull(symbol, "symbol is required");
    Objects.requireNonNull(side, "side is required");
    Objects.requireNonNull(type, "type is required");
    Objects.requireNonNull(timeInForce, "timeInForce cannot be null");
    Objects.requireNonNull(size, "size is required");
    Objects.requireNonNull(limitPrice, "limitPrice cannot be null");
    Objects.requireNonNull(stopPrice, "stopPrice cannot be null");
    Objects.requireNonNull(trailingDelta, "trailingDelta cannot be null");
    Objects.requireNonNull(icebergSize, "icebergSize cannot be null");
    Objects.requireNonNull(responseType, "responseType cannot be null");
    Objects.requireNonNull(recvWindow, "recvWindow cannot be null");

    if (type == OrderType.LIMIT && limitPrice.isEmpty()) {
      throw new IllegalArgumentException("LIMIT orders require a limit price");
    }
    if (type == OrderType.LIMIT && timeInForce.isEmpty()) {
      throw new IllegalArgumentException("LIMIT orders require timeInForce");
    }

    trailingDelta.ifPresent(delta -> {
      if (delta <= 0) {
        throw new IllegalArgumentException("trailingDelta must be positive");
      }
    });

    icebergSize.ifPresent(iceberg -> {
      if (iceberg.type() != OrderSizeType.BASE) {
        throw new IllegalArgumentException("iceberg quantity must be in base asset units");
      }
    });

    recvWindow.ifPresent(window -> {
      if (window.isNegative() || window.isZero()) {
        throw new IllegalArgumentException("recvWindow must be positive");
      }
    });

    SymbolRulesRegistry.rulesFor(symbol)
        .validate(type, size, limitPrice, stopPrice);
  }
}
