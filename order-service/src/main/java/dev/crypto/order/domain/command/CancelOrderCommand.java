package dev.crypto.order.domain.command;

import dev.crypto.order.domain.Symbol;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

public record CancelOrderCommand(
    Symbol symbol,
    Optional<Long> orderId,
    Optional<String> originalClientOrderId,
    Optional<String> newClientOrderId,
    Optional<Duration> recvWindow
) {

  public CancelOrderCommand {
    Objects.requireNonNull(symbol, "symbol is required");
    Objects.requireNonNull(orderId, "orderId cannot be null");
    Objects.requireNonNull(originalClientOrderId, "originalClientOrderId cannot be null");
    Objects.requireNonNull(newClientOrderId, "newClientOrderId cannot be null");
    Objects.requireNonNull(recvWindow, "recvWindow cannot be null");

    if (orderId.isEmpty() && originalClientOrderId.isEmpty()) {
      throw new IllegalArgumentException("Either orderId or origClientOrderId must be provided");
    }

    newClientOrderId.ifPresent(id -> {
      if (id.isBlank()) {
        throw new IllegalArgumentException("newClientOrderId must not be blank");
      }
    });

    recvWindow.ifPresent(window -> {
      if (window.isNegative() || window.isZero()) {
        throw new IllegalArgumentException("recvWindow must be positive");
      }
    });
  }
}
