package dev.crypto.order.domain.query;

import dev.crypto.order.domain.Symbol;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

public record OrderStatusQuery(
    Symbol symbol,
    Optional<Long> orderId,
    Optional<String> originalClientOrderId,
    Optional<Duration> recvWindow
) {

  public OrderStatusQuery {
    Objects.requireNonNull(symbol, "symbol is required");
    Objects.requireNonNull(orderId, "orderId cannot be null");
    Objects.requireNonNull(originalClientOrderId, "originalClientOrderId cannot be null");
    Objects.requireNonNull(recvWindow, "recvWindow cannot be null");

    if (orderId.isEmpty() && originalClientOrderId.isEmpty()) {
      throw new IllegalArgumentException("Either orderId or origClientOrderId must be provided");
    }

    originalClientOrderId.ifPresent(id -> {
      if (id.isBlank()) {
        throw new IllegalArgumentException("origClientOrderId must not be blank");
      }
    });

    recvWindow.ifPresent(window -> {
      if (window.isNegative() || window.isZero()) {
        throw new IllegalArgumentException("recvWindow must be positive");
      }
    });
  }
}
