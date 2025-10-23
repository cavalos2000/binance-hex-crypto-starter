package dev.crypto.order.domain.command;

import dev.crypto.order.domain.Symbol;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

public record CancelAllOrdersCommand(
    Symbol symbol,
    Optional<Duration> recvWindow
) {

  public CancelAllOrdersCommand {
    Objects.requireNonNull(symbol, "symbol is required");
    Objects.requireNonNull(recvWindow, "recvWindow cannot be null");
    recvWindow.ifPresent(window -> {
      if (window.isNegative() || window.isZero()) {
        throw new IllegalArgumentException("recvWindow must be positive");
      }
    });
  }
}
