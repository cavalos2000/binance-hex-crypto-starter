package dev.crypto.order.domain.query;

import dev.crypto.order.domain.Symbol;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

public record OpenOrdersQuery(
    Optional<Symbol> symbol,
    Optional<Duration> recvWindow
) {

  public OpenOrdersQuery {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    Objects.requireNonNull(recvWindow, "recvWindow cannot be null");

    recvWindow.ifPresent(window -> {
      if (window.isNegative() || window.isZero()) {
        throw new IllegalArgumentException("recvWindow must be positive");
      }
    });
  }
}
