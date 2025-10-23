package dev.crypto.order.domain;

import dev.crypto.order.domain.command.PlaceOrderIntent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SymbolRulesTest {

  @Test
  void shouldRejectQuantityWithExcessPrecision() {
    Symbol symbol = Symbol.of("BTCUSDT");
    OrderSize size = OrderSize.base(new BigDecimal("0.0001001")); // 7 decimals, rule allows 6

    assertThrows(IllegalArgumentException.class, () ->
        new PlaceOrderIntent(
            symbol,
            OrderSide.BUY,
            OrderType.MARKET,
            Optional.empty(),
            size,
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
        Optional.empty(),
        Optional.empty()
        ));
  }

  @Test
  void shouldRejectLimitOrderBelowMinNotional() {
    Symbol symbol = Symbol.of("BTCUSDT");
    OrderSize size = OrderSize.base(new BigDecimal("0.000100"));
    Price price = Price.of(new BigDecimal("50"));

    assertThrows(IllegalArgumentException.class, () ->
        new PlaceOrderIntent(
            symbol,
            OrderSide.SELL,
            OrderType.LIMIT,
            Optional.of(TimeInForce.GTC),
            size,
            Optional.of(price),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
        Optional.empty(),
        Optional.empty()
        ));
  }

  @Test
  void shouldRejectQuoteOrderBelowMinimum() {
    Symbol symbol = Symbol.of("BTCUSDT");
    OrderSize quoteSize = OrderSize.quote(new BigDecimal("5"));

    assertThrows(IllegalArgumentException.class, () ->
        new PlaceOrderIntent(
            symbol,
            OrderSide.BUY,
            OrderType.MARKET,
            Optional.empty(),
            quoteSize,
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
        Optional.empty(),
        Optional.empty()
        ));
  }

  @Test
  void shouldAcceptValidLimitOrder() {
    Symbol symbol = Symbol.of("BTCUSDT");
    OrderSize size = OrderSize.base(new BigDecimal("0.001000"));
    Price price = Price.of(new BigDecimal("30000"));

    assertDoesNotThrow(() ->
        new PlaceOrderIntent(
            symbol,
            OrderSide.BUY,
            OrderType.LIMIT,
            Optional.of(TimeInForce.GTC),
            size,
            Optional.of(price),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty()
        ));
  }
}
